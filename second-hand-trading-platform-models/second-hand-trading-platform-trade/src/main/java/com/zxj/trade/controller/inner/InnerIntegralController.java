package com.zxj.trade.controller.inner;

import com.zxj.api.trade.dto.InnerIntegralManualAdjustDTO;
import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import com.zxj.common.core.enums.ResultCode;
import com.zxj.trade.service.integral.IIntegralService;
import com.zxj.trade.support.AdminAuthSupport;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/inner/integral")
@Tag(name = "积分内部接口", description = "trade-service 内部接口")
@RequiredArgsConstructor
@Validated
public class InnerIntegralController {

    private final IIntegralService integralService;
    private final AdminAuthSupport adminAuthSupport;

    @PostMapping("/certification/reward")
    @Operation(summary = "实名认证通过赠送初始积分（1000）")
    public R<Void> grantCertificationReward(@RequestParam Long userId) {
        return integralService.grantCertificationReward(userId) ? R.ok() : R.fail(ResultCode.FAILED);
    }

    @PostMapping("/admin/adjust")
    @Operation(summary = "管理端手动调整积分")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt", required = true, in = ParameterIn.HEADER)
    public R<Void> manualAdjust(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                                @Valid @RequestBody InnerIntegralManualAdjustDTO dto) {
        adminAuthSupport.assertAdmin();
        integralService.manualAdjust(dto.getUserId(), dto.getAmount(), dto.getRemark());
        return R.ok();
    }
}
