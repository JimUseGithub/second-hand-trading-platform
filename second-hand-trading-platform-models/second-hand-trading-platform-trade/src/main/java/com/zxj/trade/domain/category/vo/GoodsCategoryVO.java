package com.zxj.trade.domain.category.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "商品分类")
public class GoodsCategoryVO {

    @Schema(description = "分类id")
    private Long categoryId;

    @Schema(description = "分类名称")
    private String name;

    @Schema(description = "排序，越小越靠前")
    private Integer sort;
}
