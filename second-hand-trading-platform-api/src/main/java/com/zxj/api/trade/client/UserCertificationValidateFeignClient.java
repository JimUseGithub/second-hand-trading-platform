package com.zxj.api.trade.client;

import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * user-service 实名校验内部接口（服务发现：user-service）。
 */
@FeignClient(name = "user-service", contextId = "userCertificationValidateFeignClient", path = "/inner/certification")
public interface UserCertificationValidateFeignClient {

    @GetMapping("/validate")
    R<Void> validate(@RequestHeader(HttpConstants.AUTHENTICATION) String authorization);
}
