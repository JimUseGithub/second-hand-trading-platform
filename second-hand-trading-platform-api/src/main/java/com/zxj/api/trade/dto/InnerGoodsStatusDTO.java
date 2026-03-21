package com.zxj.api.trade.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InnerGoodsStatusDTO {

    @NotNull
    private Long goodsId;

    /** 0上架 1下架 */
    @NotNull
    @Min(0)
    @Max(1)
    private Integer status;
}
