package com.zxj.trade.domain.goods.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "后台调整商品上下架")
public class InnerGoodsStatusDTO {

    @NotNull
    private Long goodsId;

    @NotNull
    @Min(0)
    @Max(1)
    @Schema(description = "0上架 1下架")
    private Integer status;
}
