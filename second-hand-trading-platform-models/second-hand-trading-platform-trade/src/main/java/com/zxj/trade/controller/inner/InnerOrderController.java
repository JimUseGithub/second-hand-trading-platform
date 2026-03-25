package com.zxj.trade.controller.inner;

import com.zxj.api.trade.dto.InnerOrderPageQueryDTO;
import com.zxj.api.trade.vo.InnerOrderCreditCheckVO;
import com.zxj.api.trade.vo.OrderDetailVO;
import com.zxj.api.trade.vo.OrderListItemVO;
import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import com.zxj.common.core.domain.vo.PageVO;
import com.zxj.trade.service.order.IOrderService;
import com.zxj.trade.support.AdminAuthSupport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/inner/order")
@Tag(name = "订单内部接口", description = "trade-service 内部订单能力")
@RequiredArgsConstructor
@Validated
public class InnerOrderController {

    private final IOrderService orderService;
    private final AdminAuthSupport adminAuthSupport;

    @GetMapping("/validate-credit")
    @Operation(summary = "订单评价前校验（已完成 + 评价权限）")
    public R<InnerOrderCreditCheckVO> validateCredit(@RequestParam Long orderId,
                                                     @RequestParam Long raterId) {
        return R.ok(orderService.validateForCredit(orderId, raterId));
    }

    @GetMapping("/admin/page")
    @Operation(summary = "管理端订单分页（全量）")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt", required = true, in = ParameterIn.HEADER)
    public R<PageVO<OrderListItemVO>> adminPage(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                                                @Valid InnerOrderPageQueryDTO query) {
        adminAuthSupport.assertAdmin();
        return R.ok(orderService.pageAdminOrders(query));
    }

    @GetMapping("/admin/detail/{orderId}")
    @Operation(summary = "管理端订单详情")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt", required = true, in = ParameterIn.HEADER)
    public R<OrderDetailVO> adminDetail(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                                        @PathVariable Long orderId) {
        adminAuthSupport.assertAdmin();
        return R.ok(orderService.detailAdmin(orderId));
    }
}
