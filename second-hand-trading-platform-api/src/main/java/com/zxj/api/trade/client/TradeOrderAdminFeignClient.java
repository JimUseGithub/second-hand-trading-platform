package com.zxj.api.trade.client;

import com.zxj.api.trade.dto.InnerOrderPageQueryDTO;
import com.zxj.api.trade.vo.OrderDetailVO;
import com.zxj.api.trade.vo.OrderListItemVO;
import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import com.zxj.common.core.domain.vo.PageVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "trade-service", contextId = "tradeOrderAdminFeignClient", path = "/inner/order")
public interface TradeOrderAdminFeignClient {

    @GetMapping("/admin/page")
    R<PageVO<OrderListItemVO>> adminPage(@RequestHeader(HttpConstants.AUTHENTICATION) String authorization,
                                         @SpringQueryMap InnerOrderPageQueryDTO query);

    @GetMapping("/admin/detail/{orderId}")
    R<OrderDetailVO> adminDetail(@RequestHeader(HttpConstants.AUTHENTICATION) String authorization,
                                 @PathVariable("orderId") Long orderId);
}
