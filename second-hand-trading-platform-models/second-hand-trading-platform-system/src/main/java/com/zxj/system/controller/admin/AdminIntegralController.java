package com.zxj.system.controller.admin;

import com.zxj.api.trade.client.TradeIntegralFeignClient;
import com.zxj.api.trade.dto.InnerIntegralManualAdjustDTO;
import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import com.zxj.common.core.enums.ResultCode;
import com.zxj.system.service.audit.SysAuditOperation;
import com.zxj.system.service.audit.SysOperationRecorder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/integral")
@Tag(name = "管理端-积分", description = "积分手动调整（转发 trade-service）")
@RequiredArgsConstructor
@Validated
public class AdminIntegralController {

    private final TradeIntegralFeignClient tradeIntegralFeignClient;
    private final SysOperationRecorder sysOperationRecorder;

    @PostMapping("/adjust")
    @Operation(summary = "手动调整用户积分")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<Void> adjust(@RequestHeader(value = HttpConstants.AUTHENTICATION, required = false) String token,
                          @Valid @RequestBody InnerIntegralManualAdjustDTO dto) {
        R<Void> r = tradeIntegralFeignClient.manualAdjust(token, dto);
        if (r != null && r.getCode() == ResultCode.SUCCESS.getCode()) {
            sysOperationRecorder.record(SysAuditOperation.INTEGRAL_MANUAL,
                    "userId=" + dto.getUserId() + ",amount=" + dto.getAmount() + ",remark=" + dto.getRemark());
        }
        return r;
    }
}
