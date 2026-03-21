package com.zxj.trade.domain.category.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "分类排序项")
public class GoodsCategorySortItemDTO {

    @NotNull(message = "分类id不能为空")
    @Schema(description = "分类id")
    private Long categoryId;

    @NotNull(message = "排序值不能为空")
    @Schema(description = "排序，越小越靠前")
    private Integer sort;
}
