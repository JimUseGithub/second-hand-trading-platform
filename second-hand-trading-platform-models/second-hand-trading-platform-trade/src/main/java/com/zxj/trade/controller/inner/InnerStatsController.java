package com.zxj.trade.controller.inner;

import com.zxj.api.trade.vo.TradeStatsOverviewVO;
import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import com.zxj.trade.service.stats.IStatsOverviewService;
import com.zxj.trade.support.AdminAuthSupport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/inner/stats")
@Tag(name = "数据统计（内部）", description = "供 system-service 管理端概览")
@RequiredArgsConstructor
public class InnerStatsController {

    private final IStatsOverviewService statsOverviewService;
    private final AdminAuthSupport adminAuthSupport;

    @GetMapping("/overview")
    @Operation(summary = "交易域数据概览（商品/订单/积分流水）")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<TradeStatsOverviewVO> overview(@RequestHeader(HttpConstants.AUTHENTICATION) String token) {
        adminAuthSupport.assertAdmin();
        return R.ok(statsOverviewService.overview());
    }
}
