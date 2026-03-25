package com.zxj.system.controller.admin;

import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import com.zxj.system.domain.admin.vo.AdminDashboardOverviewVO;
import com.zxj.system.service.dashboard.AdminDashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dashboard")
@Tag(name = "管理端-数据概览", description = "聚合 user-service、trade-service 统计")
@RequiredArgsConstructor
@Validated
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;

    @GetMapping("/overview")
    @Operation(summary = "数据概览（用户数、商品数、订单数、积分流水）")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<AdminDashboardOverviewVO> overview(
            @RequestHeader(value = HttpConstants.AUTHENTICATION, required = false) String token) {
        return R.ok(adminDashboardService.overview(token));
    }
}
