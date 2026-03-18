package com.zxj.usercenter.domain.admin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserStatusUpdateDTO {

    @NotNull
    private Long userId;

    @NotNull
    @Min(0)
    @Max(1)
    private Integer status;
}

