package com.zxj.api.trade.dto;

import com.zxj.common.core.domain.qo.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "管理端积分流水分页查询（按用户ID筛选）")
public class InnerIntegralRecordsPageQueryDTO extends PageQuery {

    @NotNull
    @Schema(description = "用户ID（tb_user.user_id）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;
}

