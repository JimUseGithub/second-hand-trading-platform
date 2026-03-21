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
@Schema(description = "后台新增商品")
public class InnerGoodsAddDTO {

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
    @Schema(description = "1-普通用户商品（需 sellerId） 2-平台官方")
    @Min(1)
    @Max(2)
    private Integer source;

    @Schema(description = "source=1 时必填：卖家用户id")
    private Long sellerId;

    @Schema(description = "初始状态：0上架 1下架，默认0")
    @Min(0)
    @Max(1)
    private Integer status = 0;
}
