package com.zxj.trade.client.feign;

import com.zxj.common.core.domain.R;
import com.zxj.common.core.enums.ResultCode;
import com.zxj.trade.client.UserCertificationValidateFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * 熔断/远程失败时降级：仅返回通用失败，不把下游异常信息写入 {@link R}，避免透出给调用链。
 */
@Slf4j
@Component
public class UserCertificationValidateFeignClientFallbackFactory
        implements FallbackFactory<UserCertificationValidateFeignClient> {

    @Override
    public UserCertificationValidateFeignClient create(Throwable cause) {
        return authorization -> {
            log.warn("UserCertificationValidateFeignClient fallback, remote validate unavailable");
            return R.fail(ResultCode.ERROR);
        };
    }
}
