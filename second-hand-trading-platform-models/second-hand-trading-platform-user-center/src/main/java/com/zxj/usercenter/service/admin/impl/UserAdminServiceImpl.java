package com.zxj.usercenter.service.admin.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.github.pagehelper.PageHelper;
import com.zxj.common.core.domain.vo.PageVO;
import com.zxj.common.core.enums.ResultCode;
import com.zxj.common.security.exception.ServiceException;
import com.zxj.usercenter.domain.admin.dto.UserAdminQueryDTO;
import com.zxj.usercenter.domain.admin.dto.UserCertificationAuditDTO;
import com.zxj.usercenter.domain.admin.dto.UserStatusUpdateDTO;
import com.zxj.usercenter.domain.admin.vo.UserAdminListVO;
import com.zxj.usercenter.domain.admin.vo.UserCertificationVO;
import com.zxj.usercenter.domain.user.entity.User;
import com.zxj.usercenter.domain.user.entity.UserCertification;
import com.zxj.usercenter.mapper.user.UserCertificationMapper;
import com.zxj.usercenter.mapper.user.UserMapper;
import com.zxj.usercenter.service.admin.IUserAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserAdminServiceImpl implements IUserAdminService {

    private final UserMapper userMapper;
    private final UserCertificationMapper userCertificationMapper;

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

        if (CollUtil.isEmpty(users)) {
            return PageVO.empty();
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
            UserCertification cert = certMap.get(u.getUserId());
            vo.setCertificationStatus(cert == null ? null : cert.getAuditStatus());
            return vo;
        }).toList();

        return PageVO.of(list);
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
        return BeanUtil.copyProperties(cert, UserCertificationVO.class);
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
        if (dto.getAuditStatus() == 2 && StrUtil.isBlank(dto.getAuditReason())) {
            throw new ServiceException(ResultCode.FAILED_PARAMS_VALIDATE);
        }

        cert.setAuditStatus(dto.getAuditStatus());
        cert.setAuditReason(dto.getAuditReason());
        cert.setAuditTime(LocalDateTime.now());
        return userCertificationMapper.updateById(cert) > 0;
    }
}
