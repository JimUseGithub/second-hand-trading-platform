package com.zxj.trade.domain.category.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "批量调整分类排序")
public class GoodsCategorySortDTO {

    @NotEmpty(message = "排序项不能为空")
    @Valid
    @Schema(description = "排序项列表")
    private List<GoodsCategorySortItemDTO> items;
}
