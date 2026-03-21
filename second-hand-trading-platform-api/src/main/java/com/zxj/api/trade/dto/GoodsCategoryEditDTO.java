package com.zxj.api.trade.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class GoodsCategoryEditDTO {

    @NotNull(message = "分类id不能为空")
    private Long categoryId;

    @NotBlank(message = "分类名称不能为空")
    @Size(max = 4, message = "分类名称最多4个字符")
    private String name;

    @NotNull(message = "排序不能为空")
    private Integer sort;
}
