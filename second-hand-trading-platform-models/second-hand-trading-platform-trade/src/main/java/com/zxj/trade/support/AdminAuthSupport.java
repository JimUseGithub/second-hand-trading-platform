package com.zxj.trade.support;

import com.zxj.common.core.domain.cache.LoginUserCache;
import com.zxj.common.core.enums.ResultCode;
import com.zxj.common.core.enums.UserIdentity;
import com.zxj.common.security.exception.ServiceException;
import com.zxj.common.security.service.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 内部管理接口：校验当前请求是否为管理员（依赖 TokenInterceptor 写入 ThreadLocal + Redis 缓存）。
 */
@Component
@RequiredArgsConstructor
public class AdminAuthSupport {

    private final TokenService tokenService;

    public void assertAdmin() {
        LoginUserCache cache = tokenService.getLoginUserCacheFromContext();
        if (cache == null || cache.getIdentity() == null) {
            throw new ServiceException(ResultCode.FAILED_UNAUTHORIZED);
        }
        if (!UserIdentity.ADMIN.getValue().equals(cache.getIdentity())) {
            throw new ServiceException(ResultCode.FAILED_UNAUTHORIZED);
        }
    }
}
