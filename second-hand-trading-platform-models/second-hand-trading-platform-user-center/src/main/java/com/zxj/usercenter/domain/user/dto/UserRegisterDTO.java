package com.zxj.usercenter.domain.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UserRegisterDTO {

    @NotBlank
    @Pattern(regexp = "\\\\d{10}", message = "学号格式不正确")
    private String studentId;

    @NotBlank
    @Pattern(regexp = "[\\u4e00-\\u9fa5]{2,10}", message = "姓名格式不正确")
    private String name;

    @NotBlank
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\\\d)[A-Za-z\\\\d]{6,20}$", message = "密码格式不正确")
    private String password;

    @NotBlank
    private String confirmPassword;

    @NotBlank
    @Email(message = "邮箱格式不正确")
    private String email;
}

