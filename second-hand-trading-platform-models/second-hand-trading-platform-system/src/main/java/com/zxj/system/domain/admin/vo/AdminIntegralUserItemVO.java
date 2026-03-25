package com.zxj.system.domain.admin.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "管理端-用户积分列表项")
public class AdminIntegralUserItemVO {

    @Schema(description = "用户ID（字符串）")
    private String userId;

    @Schema(description = "用户名（tb_user.name）")
    private String name;

    @Schema(description = "可用积分余额")
    private Integer balance;
}

