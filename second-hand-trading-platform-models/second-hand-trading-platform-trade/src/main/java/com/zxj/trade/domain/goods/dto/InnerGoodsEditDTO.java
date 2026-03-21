package com.zxj.trade.domain.goods.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "后台编辑商品")
public class InnerGoodsEditDTO {

    @NotNull
    private Long goodsId;

    @NotNull
    private Long categoryId;

    @NotBlank
    @Size(min = 10, max = 30)
    private String title;

    @NotNull
    @Min(1)
    @Max(10)
    private Integer conditionLevel;

    @NotNull
    @Min(1)
    private Integer price;

    @NotBlank
    @Size(min = 20, max = 200)
    private String detail;

    @NotNull
    @Min(1)
    @Max(2)
    private Integer tradeType;

    @NotEmpty
    @Size(min = 1, max = 5)
    private List<@NotBlank String> images;

    @NotNull
    @Min(1)
    @Max(2)
    private Integer source;

    @Schema(description = "source=1 时必填")
    private Long sellerId;
}
