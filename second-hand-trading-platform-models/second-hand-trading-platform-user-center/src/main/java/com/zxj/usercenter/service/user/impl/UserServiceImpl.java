package com.zxj.usercenter.service.user.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.cache.LoginUserCache;
import com.zxj.common.core.enums.ResultCode;
import com.zxj.common.core.enums.UserIdentity;
import com.zxj.common.core.utils.BCryptUtils;
import com.zxj.common.security.exception.ServiceException;
import com.zxj.common.security.service.TokenService;
import com.zxj.usercenter.domain.user.dto.UserLoginDTO;
import com.zxj.usercenter.domain.user.dto.UserRegisterDTO;
import com.zxj.usercenter.domain.user.entity.User;
import com.zxj.usercenter.domain.user.vo.LoginUserVO;
import com.zxj.usercenter.domain.user.vo.UserLoginVO;
import com.zxj.usercenter.mapper.user.UserMapper;
import com.zxj.usercenter.service.user.IUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    private final TokenService tokenService;

    @Value("${zxj.jwt.token.secret}")
    private String secret;

    @Override
    public UserLoginVO login(UserLoginDTO userLoginDTO) {
        User user = this.lambdaQuery()
                .eq(User::getStudentId, userLoginDTO.getAccount())
                .or()
                .eq(User::getEmail, userLoginDTO.getAccount())
                .one();

        if (user == null) {
            log.error("用户不存在，account:{}", userLoginDTO.getAccount());
            throw new ServiceException(ResultCode.FAILED_USER_NOT_EXISTS);
        }

        if (user.getStatus() != null && user.getStatus() == 0) {
            log.error("用户已被禁用，userId:{}", user.getUserId());
            throw new ServiceException(ResultCode.FAILED_USER_BANNED);
        }

        if (!BCryptUtils.matchesPassword(userLoginDTO.getPassword(), user.getPassword())) {
            log.error("密码错误，account:{}", userLoginDTO.getAccount());
            throw new ServiceException(ResultCode.FAILED_LOGIN);
        }

        String token = tokenService.createToken(
                user.getUserId(),
                secret,
                UserIdentity.ORDINARY.getValue(),
                user.getName(),
                null);

        if (StrUtil.isBlank(token)) {
            log.error("生成token失败，userId:{}", user.getUserId());
            throw new ServiceException(ResultCode.ERROR);
        }

        UserLoginVO userLoginVO = new UserLoginVO();
        userLoginVO.setToken(token);
        return userLoginVO;
    }

    @Override
    public boolean register(UserRegisterDTO userRegisterDTO) {
        if (!StrUtil.equals(userRegisterDTO.getPassword(), userRegisterDTO.getConfirmPassword())) {
            throw new ServiceException(ResultCode.FAILED_PARAMS_VALIDATE);
        }

        User exists = this.lambdaQuery()
                .eq(User::getStudentId, userRegisterDTO.getStudentId())
                .or()
                .eq(User::getEmail, userRegisterDTO.getEmail())
                .one();
        if (exists != null) {
            throw new ServiceException(ResultCode.AILED_USER_EXISTS);
        }

        User user = new User();
        user.setStudentId(userRegisterDTO.getStudentId());
        user.setName(userRegisterDTO.getName());
        user.setEmail(userRegisterDTO.getEmail());
        user.setPassword(BCryptUtils.encryptPassword(userRegisterDTO.getPassword()));
        user.setStatus(1);
        user.setCreditScore(100);

        return this.save(user);
    }

    @Override
    public boolean logout(String token) {
        token = removeTokenPrefix(token);
        return tokenService.deleteLoginUser(token, secret);
    }

    @Override
    public LoginUserVO info(String token) {
        token = removeTokenPrefix(token);
        LoginUserCache loginUserCache = tokenService.getLoginUserCacheFromToken(token, secret);
        if (loginUserCache == null) {
            log.error("用户信息查询不到，token:{}", token);
            throw new ServiceException(ResultCode.FAILED_UNAUTHORIZED);
        }
        return BeanUtil.copyProperties(loginUserCache, LoginUserVO.class);
    }

    private static String removeTokenPrefix(String token) {
        if (StrUtil.isNotEmpty(token) && token.startsWith(HttpConstants.PREFIX)) {
            token = token.replaceFirst(HttpConstants.PREFIX, StrUtil.EMPTY);
        }
        return token;
    }
}
