package com.zxj.system.domain.sysuser.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(name = "LoginUserVO",description = "登录用户信息获取返回对象")
public class LoginUserVO {

    @Schema(description = "用户昵称")
    private String nickName;

}
