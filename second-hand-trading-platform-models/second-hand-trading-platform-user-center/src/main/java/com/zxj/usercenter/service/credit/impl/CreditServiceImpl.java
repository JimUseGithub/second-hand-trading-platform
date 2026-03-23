package com.zxj.usercenter.service.credit.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.zxj.api.trade.client.TradeOrderCreditFeignClient;
import com.zxj.api.trade.vo.InnerOrderCreditCheckVO;
import com.zxj.common.core.domain.R;
import com.zxj.common.core.domain.cache.LoginUserCache;
import com.zxj.common.core.enums.ResultCode;
import com.zxj.common.core.enums.UserIdentity;
import com.zxj.common.core.utils.ThreadLocalUtil;
import com.zxj.common.security.exception.ServiceException;
import com.zxj.common.security.service.TokenService;
import com.zxj.usercenter.domain.credit.dto.CreditSubmitDTO;
import com.zxj.usercenter.domain.credit.vo.CreditRecordVO;
import com.zxj.usercenter.domain.credit.vo.CreditScoreVO;
import com.zxj.usercenter.domain.user.entity.CreditRecord;
import com.zxj.usercenter.domain.user.entity.User;
import com.zxj.usercenter.mapper.user.CreditRecordMapper;
import com.zxj.usercenter.mapper.user.UserMapper;
import com.zxj.usercenter.service.credit.ICreditService;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CreditServiceImpl implements ICreditService {

    private static final int RECORD_LIMIT = 100;
    private static final int DELTA_POSITIVE = 5;
    private static final int DELTA_NEGATIVE = -10;

    private final TokenService tokenService;
    private final UserMapper userMapper;
    private final CreditRecordMapper creditRecordMapper;
    private final TradeOrderCreditFeignClient tradeOrderCreditFeignClient;

    @Override
    public CreditScoreVO score(String token) {
        Long uid = assertOrdinaryAndGetUserId(token);
        User user = userMapper.selectById(uid);
        if (user == null) {
            throw new ServiceException(ResultCode.FAILED_USER_NOT_EXISTS);
        }
        CreditScoreVO vo = new CreditScoreVO();
        vo.setUserId(String.valueOf(uid));
        vo.setCreditScore(user.getCreditScore() == null ? 100 : user.getCreditScore());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean submit(String token, CreditSubmitDTO dto) {
        Long raterId = assertOrdinaryAndGetUserId(token);
        if (dto.getOrderId() == null || dto.getType() == null) {
            throw new ServiceException(ResultCode.FAILED_PARAMS_VALIDATE);
        }
        if (dto.getType() != CreditRecord.TYPE_POSITIVE && dto.getType() != CreditRecord.TYPE_NEGATIVE) {
            throw new ServiceException(ResultCode.FAILED_PARAMS_VALIDATE);
        }

        InnerOrderCreditCheckVO check = validateOrderForCredit(dto.getOrderId(), raterId);
        int delta = dto.getType() == CreditRecord.TYPE_POSITIVE ? DELTA_POSITIVE : DELTA_NEGATIVE;

        CreditRecord row = new CreditRecord();
        row.setOrderId(dto.getOrderId());
        row.setRaterId(raterId);
        Long rateeId = parseId(check.getRateeId());
        row.setRateeId(rateeId);
        row.setType(dto.getType());
        row.setScoreDelta(delta);
        try {
            if (creditRecordMapper.insert(row) <= 0) {
                throw new ServiceException(ResultCode.ERROR);
            }
        } catch (DuplicateKeyException dup) {
            throw new ServiceException(ResultCode.FAILED_CREDIT_ALREADY_RATED);
        }

        User ratee = userMapper.selectById(rateeId);
        if (ratee == null) {
            throw new ServiceException(ResultCode.FAILED_USER_NOT_EXISTS);
        }
        int current = ratee.getCreditScore() == null ? 100 : ratee.getCreditScore();
        ratee.setCreditScore(current + delta);
        return userMapper.updateById(ratee) > 0;
    }

    @Override
    public List<CreditRecordVO> records(String token) {
        Long uid = assertOrdinaryAndGetUserId(token);
        List<CreditRecord> rows = creditRecordMapper.selectList(
                Wrappers.<CreditRecord>lambdaQuery()
                        .eq(CreditRecord::getRateeId, uid)
                        .orderByDesc(CreditRecord::getCreateTime)
                        .last("LIMIT " + RECORD_LIMIT)
        );
        if (rows == null || rows.isEmpty()) {
            return Collections.emptyList();
        }
        return rows.stream().map(r -> {
            CreditRecordVO vo = BeanUtil.copyProperties(r, CreditRecordVO.class);
            vo.setId(r.getId() == null ? null : String.valueOf(r.getId()));
            vo.setOrderId(r.getOrderId() == null ? null : String.valueOf(r.getOrderId()));
            vo.setRaterId(r.getRaterId() == null ? null : String.valueOf(r.getRaterId()));
            return vo;
        }).toList();
    }

    private InnerOrderCreditCheckVO validateOrderForCredit(Long orderId, Long raterId) {
        try {
            R<InnerOrderCreditCheckVO> resp = tradeOrderCreditFeignClient.validateForCredit(orderId, raterId);
            if (resp == null || resp.getCode() != ResultCode.SUCCESS.getCode() || resp.getData() == null) {
                throw new ServiceException(ResultCode.ERROR);
            }
            return resp.getData();
        } catch (FeignException e) {
            throw new ServiceException(ResultCode.ERROR);
        }
    }

    private Long assertOrdinaryAndGetUserId(String token) {
        LoginUserCache cache = tokenService.getLoginUserCacheFromContext();
        if (cache == null || cache.getIdentity() == null) {
            throw new ServiceException(ResultCode.FAILED_UNAUTHORIZED);
        }
        if (!UserIdentity.ORDINARY.getValue().equals(cache.getIdentity())) {
            throw new ServiceException(ResultCode.FAILED_UNAUTHORIZED);
        }
        Long userId = ThreadLocalUtil.getUserId();
        if (userId == null) {
            throw new ServiceException(ResultCode.FAILED_UNAUTHORIZED);
        }
        return userId;
    }

    private static Long parseId(String id) {
        try {
            return Long.valueOf(id);
        } catch (Exception e) {
            throw new ServiceException(ResultCode.ERROR);
        }
    }
}
