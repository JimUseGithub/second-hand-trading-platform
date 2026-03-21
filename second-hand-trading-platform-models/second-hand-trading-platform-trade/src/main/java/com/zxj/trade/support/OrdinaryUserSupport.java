package com.zxj.trade.support;

import com.zxj.common.core.domain.cache.LoginUserCache;
import com.zxj.common.core.enums.ResultCode;
import com.zxj.common.core.enums.UserIdentity;
import com.zxj.common.core.utils.ThreadLocalUtil;
import com.zxj.common.security.exception.ServiceException;
import com.zxj.common.security.service.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * C 端接口：校验普通用户并返回 userId。
 */
@Component
@RequiredArgsConstructor
public class OrdinaryUserSupport {

    private final TokenService tokenService;

    public long requireOrdinaryUserId() {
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
}
