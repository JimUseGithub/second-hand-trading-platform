package com.zxj.api.trade.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class GoodsCategorySortDTO {

    @NotEmpty(message = "排序项不能为空")
    @Valid
    private List<GoodsCategorySortItemDTO> items;
}
