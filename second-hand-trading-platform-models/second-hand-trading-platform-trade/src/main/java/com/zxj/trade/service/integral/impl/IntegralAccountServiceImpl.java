package com.zxj.trade.service.integral.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.zxj.api.trade.vo.IntegralBalanceVO;
import com.zxj.api.trade.vo.IntegralRecordItemVO;
import com.zxj.trade.domain.integral.entity.IntegralRecord;
import com.zxj.trade.domain.integral.entity.UserIntegral;
import com.zxj.trade.mapper.integral.IntegralRecordMapper;
import com.zxj.trade.mapper.integral.UserIntegralMapper;
import com.zxj.trade.service.integral.IIntegralAccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IntegralAccountServiceImpl implements IIntegralAccountService {

    private final UserIntegralMapper userIntegralMapper;
    private final IntegralRecordMapper integralRecordMapper;

    @Override
    public IntegralBalanceVO getBalance(long userId) {
        UserIntegral acc = userIntegralMapper.selectOne(
                Wrappers.<UserIntegral>lambdaQuery().eq(UserIntegral::getUserId, userId)
        );
        IntegralBalanceVO vo = new IntegralBalanceVO();
        if (acc == null) {
            vo.setBalance(0);
            vo.setFrozenBalance(0);
        } else {
            vo.setBalance(acc.getBalance() == null ? 0 : acc.getBalance());
            vo.setFrozenBalance(acc.getFrozenBalance() == null ? 0 : acc.getFrozenBalance());
        }
        return vo;
    }

    @Override
    public List<IntegralRecordItemVO> listRecentRecords(long userId) {
        List<IntegralRecord> rows = integralRecordMapper.selectList(
                Wrappers.<IntegralRecord>lambdaQuery()
                        .eq(IntegralRecord::getUserId, userId)
                        .orderByDesc(IntegralRecord::getCreateTime)
                        .last("LIMIT " + MAX_RECORDS)
        );
        if (rows == null || rows.isEmpty()) {
            return Collections.emptyList();
        }
        return rows.stream().map(r -> {
            IntegralRecordItemVO vo = BeanUtil.copyProperties(r, IntegralRecordItemVO.class);
            vo.setId(r.getId() == null ? null : String.valueOf(r.getId()));
            return vo;
        }).toList();
    }
}
