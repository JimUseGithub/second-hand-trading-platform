package com.zxj.api.trade.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class GoodsCategoryAddDTO {

    @NotBlank(message = "分类名称不能为空")
    @Size(max = 4, message = "分类名称最多4个字符")
    private String name;

    /** 排序，越小越靠前；不传则默认0 */
    private Integer sort;
}
