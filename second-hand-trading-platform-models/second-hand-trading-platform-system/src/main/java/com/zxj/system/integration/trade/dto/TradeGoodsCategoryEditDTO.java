package com.zxj.system.integration.trade.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TradeGoodsCategoryEditDTO {
    @NotNull
    private Long categoryId;
    @NotBlank
    @Size(max = 4)
    private String name;
    @NotNull
    private Integer sort;
}
