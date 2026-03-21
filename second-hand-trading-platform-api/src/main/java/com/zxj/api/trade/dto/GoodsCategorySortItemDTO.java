package com.zxj.api.trade.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GoodsCategorySortItemDTO {

    @NotNull(message = "分类id不能为空")
    private Long categoryId;

    @NotNull(message = "排序值不能为空")
    private Integer sort;
}
