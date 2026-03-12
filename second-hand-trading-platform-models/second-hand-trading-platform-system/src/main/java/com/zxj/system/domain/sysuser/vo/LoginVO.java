package com.zxj.system.domain.sysuser.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(name = "LoginVO", description = "登录返回对象")
public class LoginVO {
    @Schema(description = "jwt token")
    private String token;
}
