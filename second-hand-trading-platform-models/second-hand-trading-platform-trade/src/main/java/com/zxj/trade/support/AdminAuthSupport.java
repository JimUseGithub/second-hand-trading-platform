package com.zxj.trade.support;

import cn.hutool.core.util.StrUtil;
import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.cache.LoginUserCache;
import com.zxj.common.core.enums.ResultCode;
import com.zxj.common.core.enums.UserIdentity;
import com.zxj.common.core.utils.ThreadLocalUtil;
import com.zxj.common.security.exception.ServiceException;
import com.zxj.common.security.service.TokenService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 内部管理接口：校验当前请求是否为管理员。
 * <p>
 * 优先使用 {@link com.zxj.common.security.interceptor.TokenInterceptor} 已写入的 ThreadLocal + Redis；
 * 若上下文为空（例如部分网关/代理改写 Header 时机、或 Feign 与 MVC 边界导致拦截器未写入 userKey），
 * 则从当前 {@link HttpServletRequest} 读取 {@code Authorization}，解析 JWT 并加载 Redis 中的 {@link LoginUserCache}，
 * 校验管理员身份后<strong>回填 ThreadLocal</strong>，与拦截器成功路径保持一致。
 * </p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminAuthSupport {

    private final TokenService tokenService;

    @Value("${zxj.jwt.token.secret}")
    private String jwtSecret;

    public void assertAdmin() {
        LoginUserCache cache = tokenService.getLoginUserCacheFromContext();
        if (!isAdmin(cache)) {
            if (log.isDebugEnabled()) {
                log.debug("AdminAuthSupport: 上下文无有效管理员缓存，尝试从 Authorization 头兜底解析");
            }
            cache = populateContextFromAuthorizationHeader();
        }
        if (!isAdmin(cache)) {
            throw new ServiceException(ResultCode.FAILED_UNAUTHORIZED);
        }
    }

    private static boolean isAdmin(LoginUserCache cache) {
        return cache != null
                && cache.getIdentity() != null
                && UserIdentity.ADMIN.getValue().equals(cache.getIdentity());
    }

    /**
     * 与 {@link com.zxj.common.security.interceptor.TokenInterceptor#getToken(HttpServletRequest)} 行为对齐：支持 Bearer 前缀。
     */
    private static String extractRawJwt(String headerValue) {
        if (StrUtil.isBlank(headerValue)) {
            return null;
        }
        String t = headerValue.trim();
        if (t.startsWith(HttpConstants.PREFIX)) {
            return t.substring(HttpConstants.PREFIX.length()).trim();
        }
        return t;
    }

    private LoginUserCache populateContextFromAuthorizationHeader() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            log.debug("AdminAuthSupport: RequestContextHolder 无 Servlet 请求属性，无法兜底解析 token");
            return null;
        }
        HttpServletRequest request = attrs.getRequest();
        String rawHeader = request.getHeader(HttpConstants.AUTHENTICATION);
        String token = extractRawJwt(rawHeader);
        if (StrUtil.isBlank(token)) {
            return null;
        }
        Claims claims = tokenService.getClaimsFromToken(token, jwtSecret);
        if (claims == null) {
            log.debug("AdminAuthSupport: JWT 解析失败或与当前服务 secret 不一致");
            return null;
        }
        String userKey = tokenService.getUserKey(claims);
        LoginUserCache cache = tokenService.getLoginUserCache(userKey);
        if (!isAdmin(cache)) {
            return null;
        }
        // 与 TokenInterceptor 成功路径对齐，避免后续代码只认 ThreadLocal
        ThreadLocalUtil.setUserId(tokenService.getUserId(claims));
        ThreadLocalUtil.setUserKey(userKey);
        tokenService.extendToken(claims);
        return cache;
    }
}
