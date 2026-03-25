package com.zxj.api.trade.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "管理端批量查询积分余额")
public class InnerIntegralBatchBalanceDTO {

    @NotEmpty
    @Schema(description = "用户ID列表（tb_user.user_id）", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Long> userIds;
}

