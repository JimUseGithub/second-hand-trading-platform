package com.zxj.trade.domain.category.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "新增商品分类")
public class GoodsCategoryAddDTO {

    @NotBlank(message = "分类名称不能为空")
    @Size(max = 4, message = "分类名称最多4个字符")
    @Schema(description = "分类名称")
    private String name;

    @Schema(description = "排序，越小越靠前；不传则默认0")
    private Integer sort;
}
