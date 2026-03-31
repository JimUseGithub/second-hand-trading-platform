package com.zxj.usercenter.service.admin.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.zxj.api.trade.client.TradeIntegralFeignClient;
import com.zxj.api.user.vo.UserStatsOverviewVO;
import com.zxj.common.core.domain.R;
import com.zxj.common.core.domain.vo.PageVO;
import com.zxj.common.core.enums.ResultCode;
import com.zxj.common.security.exception.ServiceException;
import com.zxj.api.user.dto.UserAdminQueryDTO;
import com.zxj.api.user.dto.UserCertificationAuditDTO;
import com.zxj.api.user.dto.UserStatusUpdateDTO;
import com.zxj.api.user.vo.UserAdminListVO;
import com.zxj.api.user.vo.UserCertificationVO;
import com.zxj.usercenter.domain.user.entity.User;
import com.zxj.usercenter.domain.user.entity.UserCertification;
import com.zxj.usercenter.mapper.user.UserCertificationMapper;
import com.zxj.usercenter.mapper.user.UserMapper;
import com.zxj.usercenter.service.admin.IUserAdminService;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserAdminServiceImpl implements IUserAdminService {

    private final UserMapper userMapper;
    private final UserCertificationMapper userCertificationMapper;
    private final TradeIntegralFeignClient tradeIntegralFeignClient;

    @Override
    public UserStatsOverviewVO statsOverview() {
        long total = userMapper.selectCount(null);
        UserStatsOverviewVO vo = new UserStatsOverviewVO();
        vo.setUserTotal(String.valueOf(total));
        return vo;
    }

    @Override
    public PageVO<UserAdminListVO> page(UserAdminQueryDTO queryDTO) {
        PageHelper.startPage(queryDTO.getPageNum(), queryDTO.getPageSize());

        List<User> users = userMapper.selectList(
                Wrappers.<User>lambdaQuery()
                        .like(StrUtil.isNotBlank(queryDTO.getStudentId()), User::getStudentId, queryDTO.getStudentId())
                        .like(StrUtil.isNotBlank(queryDTO.getName()), User::getName, queryDTO.getName())
                        .eq(queryDTO.getStatus() != null, User::getStatus, queryDTO.getStatus())
                        .orderByDesc(User::getCreateTime)
        );

        PageInfo<User> pageInfo = new PageInfo<>(users);
        long total = pageInfo.getTotal();
        int pageSize = pageInfo.getPageSize();
        if (total <= 0) {
            return PageVO.empty();
        }
        if (CollUtil.isEmpty(users)) {
            return PageVO.of(Collections.emptyList(), total, pageSize);
        }

        List<Long> userIds = users.stream().map(User::getUserId).toList();
        List<UserCertification> certifications = userCertificationMapper.selectList(
                Wrappers.<UserCertification>lambdaQuery()
                        .in(UserCertification::getUserId, userIds)
        );

        Map<Long, UserCertification> certMap = certifications.stream()
                .collect(Collectors.toMap(UserCertification::getUserId, c -> c, (a, b) -> a));

        List<UserAdminListVO> list = users.stream().map(u -> {
            UserAdminListVO vo = BeanUtil.copyProperties(u, UserAdminListVO.class);
            vo.setUserId(u.getUserId() == null ? null : String.valueOf(u.getUserId()));
            UserCertification cert = certMap.get(u.getUserId());
            vo.setCertificationStatus(cert == null ? null : cert.getAuditStatus());
            return vo;
        }).toList();

        return PageVO.of(list, total, pageSize);
    }

    @Override
    public UserCertificationVO certificationDetail(Long userId) {
        UserCertification cert = userCertificationMapper.selectOne(
                Wrappers.<UserCertification>lambdaQuery()
                        .eq(UserCertification::getUserId, userId)
        );
        if (cert == null) {
            throw new ServiceException(ResultCode.FAILED_NOT_EXISTS);
        }
        UserCertificationVO vo = BeanUtil.copyProperties(cert, UserCertificationVO.class);
        vo.setUserId(cert.getUserId() == null ? null : String.valueOf(cert.getUserId()));
        return vo;
    }

    @Override
    public boolean updateStatus(UserStatusUpdateDTO dto) {
        User user = userMapper.selectById(dto.getUserId());
        if (user == null) {
            throw new ServiceException(ResultCode.FAILED_USER_NOT_EXISTS);
        }
        user.setStatus(dto.getStatus());
        return userMapper.updateById(user) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean auditCertification(UserCertificationAuditDTO dto) {
        UserCertification cert = userCertificationMapper.selectOne(
                Wrappers.<UserCertification>lambdaQuery()
                        .eq(UserCertification::getUserId, dto.getUserId())
        );
        if (cert == null) {
            throw new ServiceException(ResultCode.FAILED_NOT_EXISTS);
        }
        if (dto.getAuditStatus() == null || (dto.getAuditStatus() != 1 && dto.getAuditStatus() != 2)) {
            throw new ServiceException(ResultCode.FAILED_PARAMS_VALIDATE);
        }
        Integer currentStatus = cert.getAuditStatus();
        Integer targetStatus = dto.getAuditStatus();

        if (currentStatus != null && currentStatus == 1) {
            if (targetStatus == 1) {
                return true;
            }
            throw new ServiceException(ResultCode.FAILED_PARAMS_VALIDATE);
        }
        if (dto.getAuditStatus() == 2 && StrUtil.isBlank(dto.getAuditReason())) {
            throw new ServiceException(ResultCode.FAILED_PARAMS_VALIDATE);
        }

        cert.setAuditStatus(targetStatus);
        cert.setAuditReason(targetStatus == 2 ? dto.getAuditReason() : null);
        cert.setAuditTime(LocalDateTime.now());
        boolean updated = userCertificationMapper.updateById(cert) > 0;
        if (!updated) {
            return false;
        }

        if (targetStatus == 1) {
            grantCertificationIntegral(dto.getUserId());
        }

        return true;
    }

    private void grantCertificationIntegral(Long userId) {
        try {
            R<Void> resp = tradeIntegralFeignClient.grantCertificationReward(userId);
            if (resp == null || resp.getCode() != ResultCode.SUCCESS.getCode()) {
                throw new ServiceException(ResultCode.ERROR);
            }
        } catch (FeignException e) {
            throw new ServiceException(ResultCode.ERROR);
        }
    }
}
