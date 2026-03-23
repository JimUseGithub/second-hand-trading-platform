package com.zxj.trade.domain.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "积分下单")
public class OrderCreateDTO {

    @NotNull(message = "商品id不能为空")
    @Schema(description = "商品id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long goodsId;
}
