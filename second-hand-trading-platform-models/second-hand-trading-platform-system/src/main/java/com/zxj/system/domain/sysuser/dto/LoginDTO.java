package com.zxj.system.domain.sysuser.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(name = "LoginDTO", description = "登录参数")
public class LoginDTO {
    /**
     * 账号
     */
    @Schema(description = "账号")
    @NotNull
    private String userAccount;
    /**
     * 密码
     */
    @Schema(description = "密码")
    @NotNull
    private String password;
}
