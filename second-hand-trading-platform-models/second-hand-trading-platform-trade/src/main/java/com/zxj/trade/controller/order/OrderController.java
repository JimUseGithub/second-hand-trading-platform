package com.zxj.trade.controller.order;

import com.zxj.api.trade.vo.OrderDetailVO;
import com.zxj.api.trade.vo.OrderListItemVO;
import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import com.zxj.common.core.domain.vo.PageVO;
import com.zxj.trade.domain.order.dto.OrderCreateDTO;
import com.zxj.trade.domain.order.dto.OrderListQueryDTO;
import com.zxj.trade.service.order.IOrderService;
import com.zxj.trade.support.OrdinaryUserSupport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/order")
@Tag(name = "订单（C端）", description = "积分下单、订单查询、确认收货")
@RequiredArgsConstructor
@Validated
public class OrderController {

    private final IOrderService orderService;
    private final OrdinaryUserSupport ordinaryUserSupport;

    @PostMapping("/create")
    @Operation(summary = "积分下单（冻结积分+创建订单+商品已下单，同一事务）")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "jwt token", required = true, in = ParameterIn.HEADER)
    public R<String> create(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                        @Valid @RequestBody OrderCreateDTO dto) {
        long uid = ordinaryUserSupport.requireOrdinaryUserId();
        String orderId = orderService.placeOrder(token, uid, dto);
        return R.ok(orderId);
    }

    @GetMapping("/list")
    @Operation(summary = "我的订单分页（我买的/我卖的）")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "jwt token", required = true, in = ParameterIn.HEADER)
    public R<PageVO<OrderListItemVO>> list(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                                           @Valid OrderListQueryDTO query) {
        long uid = ordinaryUserSupport.requireOrdinaryUserId();
        return R.ok(orderService.pageMyOrders(uid, query));
    }

    @GetMapping("/detail/{orderId}")
    @Operation(summary = "订单详情（买卖双方可见）")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "jwt token", required = true, in = ParameterIn.HEADER)
    public R<OrderDetailVO> detail(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                                   @PathVariable Long orderId) {
        long uid = ordinaryUserSupport.requireOrdinaryUserId();
        return R.ok(orderService.detail(uid, orderId));
    }

    @PutMapping("/confirm/{orderId}")
    @Operation(summary = "确认收货（买家，解冻划扣+卖家入账+流水，同一事务）")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "jwt token", required = true, in = ParameterIn.HEADER)
    public R<Void> confirm(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                           @PathVariable Long orderId) {
        long uid = ordinaryUserSupport.requireOrdinaryUserId();
        orderService.confirmReceipt(token, uid, orderId);
        return R.ok();
    }
}
