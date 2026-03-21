package com.zxj.system.integration.trade.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TradeGoodsCategoryAddDTO {
    @NotBlank
    @Size(max = 4)
    private String name;
    private Integer sort;
}
