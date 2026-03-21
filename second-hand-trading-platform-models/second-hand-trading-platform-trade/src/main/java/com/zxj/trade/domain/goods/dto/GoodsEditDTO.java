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
@Schema(description = "编辑商品（C端）")
public class GoodsEditDTO {

    @NotNull(message = "商品id不能为空")
    @Schema(description = "商品id")
    private Long goodsId;

    @NotNull(message = "分类不能为空")
    private Long categoryId;

    @NotBlank
    @Size(min = 10, max = 30, message = "标题长度为10-30个字符")
    private String title;

    @NotNull
    @Min(1)
    @Max(10)
    private Integer conditionLevel;

    @NotNull
    @Min(1)
    private Integer price;

    @NotBlank
    @Size(min = 20, max = 200, message = "详情长度为20-200个字符")
    private String detail;

    @NotNull
    @Min(1)
    @Max(2)
    private Integer tradeType;

    @NotEmpty
    @Size(min = 1, max = 5, message = "图片数量为1-5张")
    private List<@NotBlank String> images;
}
