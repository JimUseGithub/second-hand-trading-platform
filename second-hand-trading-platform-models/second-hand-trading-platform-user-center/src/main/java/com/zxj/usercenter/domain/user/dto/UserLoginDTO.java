package com.zxj.usercenter.domain.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserLoginDTO {

    @NotBlank
    private String account;

    @NotBlank
    private String password;
}

