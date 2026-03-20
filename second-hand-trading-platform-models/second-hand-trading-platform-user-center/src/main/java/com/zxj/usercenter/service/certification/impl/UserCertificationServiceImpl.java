package com.zxj.usercenter.service.certification.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.cache.LoginUserCache;
import com.zxj.common.core.enums.ResultCode;
import com.zxj.common.core.enums.UserIdentity;
import com.zxj.common.security.exception.ServiceException;
import com.zxj.common.security.service.TokenService;
import com.zxj.usercenter.domain.certification.dto.UserCertificationSubmitDTO;
import com.zxj.usercenter.domain.certification.vo.UserCertificationDetailVO;
import com.zxj.usercenter.domain.certification.vo.UserCertificationStatusVO;
import com.zxj.usercenter.domain.user.entity.User;
import com.zxj.usercenter.domain.user.entity.UserCertification;
import com.zxj.usercenter.mapper.user.UserCertificationMapper;
import com.zxj.usercenter.mapper.user.UserMapper;
import com.zxj.usercenter.service.certification.IUserCertificationService;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserCertificationServiceImpl implements IUserCertificationService {

    private final TokenService tokenService;
    private final UserMapper userMapper;
    private final UserCertificationMapper userCertificationMapper;

    @Value("${zxj.jwt.token.secret}")
    private String secret;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean submit(String token, UserCertificationSubmitDTO dto) {
        LoginInfo loginInfo = assertOrdinaryAndGetUserId(token);

        User user = userMapper.selectById(loginInfo.userId());
        if (user == null) {
            throw new ServiceException(ResultCode.FAILED_USER_NOT_EXISTS);
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new ServiceException(ResultCode.FAILED_USER_BANNED);
        }
        if (!StrUtil.equals(dto.getStudentId(), user.getStudentId()) || !StrUtil.equals(dto.getName(), user.getName())) {
            throw new ServiceException(ResultCode.FAILED_PARAMS_VALIDATE);
        }

        UserCertification exist = userCertificationMapper.selectOne(
                Wrappers.<UserCertification>lambdaQuery()
                        .eq(UserCertification::getUserId, loginInfo.userId())
        );

        if (exist != null) {
            if (exist.getAuditStatus() != null && exist.getAuditStatus() == 1) {
                throw new ServiceException(ResultCode.FAILED_ALREADY_EXISTS);
            }
            if (exist.getAuditStatus() != null && exist.getAuditStatus() == 0) {
                throw new ServiceException(ResultCode.FAILED_ALREADY_EXISTS);
            }

            exist.setStudentId(dto.getStudentId());
            exist.setName(dto.getName());
            exist.setStudentCardImg(dto.getStudentCardImg());
            exist.setAuditStatus(0);
            exist.setAuditReason(null);
            exist.setAuditTime(null);
            return userCertificationMapper.updateById(exist) > 0;
        }

        UserCertification cert = new UserCertification();
        cert.setUserId(loginInfo.userId());
        cert.setStudentId(dto.getStudentId());
        cert.setName(dto.getName());
        cert.setStudentCardImg(dto.getStudentCardImg());
        cert.setAuditStatus(0);
        return userCertificationMapper.insert(cert) > 0;
    }

    @Override
    public UserCertificationStatusVO status(String token) {
        LoginInfo loginInfo = assertOrdinaryAndGetUserId(token);

        UserCertification cert = userCertificationMapper.selectOne(
                Wrappers.<UserCertification>lambdaQuery()
                        .eq(UserCertification::getUserId, loginInfo.userId())
        );

        UserCertificationStatusVO vo = new UserCertificationStatusVO();
        if (cert == null) {
            vo.setSubmitted(false);
            vo.setAuditStatus(null);
            vo.setAuditReason(null);
            return vo;
        }

        vo.setSubmitted(true);
        vo.setAuditStatus(cert.getAuditStatus());
        vo.setAuditReason(cert.getAuditReason());
        return vo;
    }

    @Override
    public UserCertificationDetailVO detail(String token) {
        LoginInfo loginInfo = assertOrdinaryAndGetUserId(token);

        UserCertification cert = userCertificationMapper.selectOne(
                Wrappers.<UserCertification>lambdaQuery()
                        .eq(UserCertification::getUserId, loginInfo.userId())
        );
        if (cert == null) {
            throw new ServiceException(ResultCode.FAILED_NOT_EXISTS);
        }
        return BeanUtil.copyProperties(cert, UserCertificationDetailVO.class);
    }

    @Override
    public boolean validateUserStatusAndCertified(String token) {
        LoginInfo loginInfo = assertOrdinaryAndGetUserId(token);

        User user = userMapper.selectById(loginInfo.userId());
        if (user == null) {
            throw new ServiceException(ResultCode.FAILED_USER_NOT_EXISTS);
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new ServiceException(ResultCode.FAILED_USER_BANNED);
        }

        UserCertification cert = userCertificationMapper.selectOne(
                Wrappers.<UserCertification>lambdaQuery()
                        .select(UserCertification::getAuditStatus)
                        .eq(UserCertification::getUserId, loginInfo.userId())
        );
        return cert != null && cert.getAuditStatus() != null && cert.getAuditStatus() == 1;
    }

    private LoginInfo assertOrdinaryAndGetUserId(String token) {
        token = removeTokenPrefix(token);
        LoginUserCache cache = tokenService.getLoginUserCacheFromToken(token, secret);
        if (cache == null || cache.getIdentity() == null) {
            throw new ServiceException(ResultCode.FAILED_UNAUTHORIZED);
        }
        if (!UserIdentity.ORDINARY.getValue().equals(cache.getIdentity())) {
            throw new ServiceException(ResultCode.FAILED_UNAUTHORIZED);
        }

        Claims claims = tokenService.getClaimsFromToken(token, secret);
        if (claims == null) {
            throw new ServiceException(ResultCode.FAILED_UNAUTHORIZED);
        }
        Long userId = tokenService.getUserId(claims);
        if (userId == null) {
            throw new ServiceException(ResultCode.FAILED_UNAUTHORIZED);
        }
        return new LoginInfo(userId, cache.getUserKey(), LocalDateTime.now());
    }

    private static String removeTokenPrefix(String token) {
        if (StrUtil.isNotEmpty(token) && token.startsWith(HttpConstants.PREFIX)) {
            token = token.replaceFirst(HttpConstants.PREFIX, StrUtil.EMPTY);
        }
        return token;
    }

    private record LoginInfo(Long userId, String userKey, LocalDateTime now) {
    }
}

