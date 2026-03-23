package com.zxj.api.trade.client;

import com.zxj.api.trade.vo.InnerOrderCreditCheckVO;
import com.zxj.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * trade-service 订单内部校验接口（供 user-service 评价前校验）。
 */
@FeignClient(name = "trade-service", contextId = "tradeOrderCreditFeignClient", path = "/inner/order")
public interface TradeOrderCreditFeignClient {

    @GetMapping("/validate-credit")
    R<InnerOrderCreditCheckVO> validateForCredit(@RequestParam("orderId") Long orderId,
                                                 @RequestParam("raterId") Long raterId);
}
