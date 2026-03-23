package com.zxj.trade.domain.order.dto;

import com.zxj.common.core.domain.qo.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "我的订单列表")
public class OrderListQueryDTO extends PageQuery {

    @NotBlank(message = "side不能为空")
    @Pattern(regexp = "buyer|seller", message = "side只能为buyer或seller")
    @Schema(description = "buyer=我买的，seller=我卖的", requiredMode = Schema.RequiredMode.REQUIRED, allowableValues = {"buyer", "seller"})
    private String side;

    @Schema(description = "订单状态：0-待确认收货，1-已完成；不传则全部")
    private Integer status;
}
