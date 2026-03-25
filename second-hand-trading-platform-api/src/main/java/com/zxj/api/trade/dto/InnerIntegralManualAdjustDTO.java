package com.zxj.api.trade.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "管理端积分手动调整")
public class InnerIntegralManualAdjustDTO {

    @NotNull
    @Schema(description = "目标用户 tb_user.user_id")
    private Long userId;

    @NotNull
    @Schema(description = "变动积分，正增负减")
    private Integer amount;

    @NotBlank
    @Size(max = 100)
    @Schema(description = "调整原因（写入流水 remark）")
    private String remark;
}
