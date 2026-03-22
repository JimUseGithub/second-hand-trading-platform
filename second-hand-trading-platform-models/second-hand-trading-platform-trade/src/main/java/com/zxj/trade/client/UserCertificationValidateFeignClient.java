package com.zxj.trade.client;

import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import com.zxj.trade.client.feign.UserCertificationFeignClientConfiguration;
import com.zxj.trade.client.feign.UserCertificationValidateFeignClientFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * user-service 实名校验（Nacos 服务发现 + OpenFeign）。
 */
@FeignClient(
        name = "user-service",
        contextId = "userCertificationValidateFeignClient",
        path = "/inner/certification",
        fallbackFactory = UserCertificationValidateFeignClientFallbackFactory.class,
        configuration = UserCertificationFeignClientConfiguration.class
)
public interface UserCertificationValidateFeignClient {

    @GetMapping("/validate")
    R<Void> validate(@RequestHeader(HttpConstants.AUTHENTICATION) String authorization);
}
