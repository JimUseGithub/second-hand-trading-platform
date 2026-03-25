package com.zxj.api.trade.client;

import com.zxj.api.trade.dto.InnerIntegralManualAdjustDTO;
import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * trade-service 积分内部接口（如 user-center 实名通过后赠送积分）。
 * <p>服务发现：{@code spring.application.name = trade-service}
 */
@FeignClient(name = "trade-service", contextId = "tradeIntegralFeignClient", path = "/inner/integral")
public interface TradeIntegralFeignClient {

    @PostMapping("/certification/reward")
    R<Void> grantCertificationReward(@RequestParam("userId") Long userId);

    @PostMapping("/admin/adjust")
    R<Void> manualAdjust(@RequestHeader(HttpConstants.AUTHENTICATION) String authorization,
                         @RequestBody InnerIntegralManualAdjustDTO dto);
}
