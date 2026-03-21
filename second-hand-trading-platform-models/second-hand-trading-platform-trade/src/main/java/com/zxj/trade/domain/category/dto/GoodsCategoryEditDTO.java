package com.zxj.trade.domain.category.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "编辑商品分类")
public class GoodsCategoryEditDTO {

    @NotNull(message = "分类id不能为空")
    @Schema(description = "分类id")
    private Long categoryId;

    @NotBlank(message = "分类名称不能为空")
    @Size(max = 4, message = "分类名称最多4个字符")
    @Schema(description = "分类名称")
    private String name;

    @NotNull(message = "排序不能为空")
    @Schema(description = "排序，越小越靠前")
    private Integer sort;
}
