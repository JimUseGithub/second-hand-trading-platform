package com.zxj.system.integration.trade.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TradeInnerGoodsStatusDTO {
    @NotNull
    private Long goodsId;
    @NotNull
    @Min(0)
    @Max(1)
    private Integer status;
}
