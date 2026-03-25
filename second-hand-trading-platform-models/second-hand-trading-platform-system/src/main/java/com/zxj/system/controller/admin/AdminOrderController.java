package com.zxj.system.controller.admin;

import com.zxj.api.trade.dto.InnerOrderPageQueryDTO;
import com.zxj.api.trade.vo.OrderDetailVO;
import com.zxj.api.trade.vo.OrderListItemVO;
import com.zxj.api.trade.client.TradeOrderAdminFeignClient;
import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import com.zxj.common.core.domain.vo.PageVO;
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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/order")
@Tag(name = "管理端-订单", description = "转发 trade-service 订单查询")
@RequiredArgsConstructor
@Validated
public class AdminOrderController {

    private final TradeOrderAdminFeignClient tradeOrderAdminFeignClient;

    @GetMapping("/page")
    @Operation(summary = "订单分页（全量）")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<PageVO<OrderListItemVO>> page(@RequestHeader(value = HttpConstants.AUTHENTICATION, required = false) String token,
                                           @Valid InnerOrderPageQueryDTO query) {
        return tradeOrderAdminFeignClient.adminPage(token, query);
    }

    @GetMapping("/detail/{orderId}")
    @Operation(summary = "订单详情")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<OrderDetailVO> detail(@RequestHeader(value = HttpConstants.AUTHENTICATION, required = false) String token,
                                   @PathVariable Long orderId) {
        return tradeOrderAdminFeignClient.adminDetail(token, orderId);
    }
}
