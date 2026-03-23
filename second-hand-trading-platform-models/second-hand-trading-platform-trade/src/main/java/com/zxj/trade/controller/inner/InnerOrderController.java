package com.zxj.trade.controller.inner;

import com.zxj.api.trade.vo.InnerOrderCreditCheckVO;
import com.zxj.common.core.domain.R;
import com.zxj.trade.service.order.IOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/inner/order")
@Tag(name = "订单内部接口", description = "trade-service 内部订单能力")
@RequiredArgsConstructor
public class InnerOrderController {

    private final IOrderService orderService;

    @GetMapping("/validate-credit")
    @Operation(summary = "订单评价前校验（已完成 + 评价权限）")
    public R<InnerOrderCreditCheckVO> validateCredit(@RequestParam Long orderId,
                                                     @RequestParam Long raterId) {
        return R.ok(orderService.validateForCredit(orderId, raterId));
    }
}
