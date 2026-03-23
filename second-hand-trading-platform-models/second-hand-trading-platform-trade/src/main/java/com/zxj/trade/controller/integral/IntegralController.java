package com.zxj.trade.controller.integral;

import com.zxj.api.trade.vo.IntegralBalanceVO;
import com.zxj.api.trade.vo.IntegralRecordItemVO;
import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import com.zxj.trade.service.integral.IIntegralAccountService;
import com.zxj.trade.support.OrdinaryUserSupport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/integral")
@Tag(name = "积分（C端）", description = "余额与流水查询")
@RequiredArgsConstructor
public class IntegralController {

    private final IIntegralAccountService integralAccountService;
    private final OrdinaryUserSupport ordinaryUserSupport;

    @GetMapping("/balance")
    @Operation(summary = "积分余额（可用 + 冻结）")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "jwt token", required = true, in = ParameterIn.HEADER)
    public R<IntegralBalanceVO> balance(@RequestHeader(HttpConstants.AUTHENTICATION) String token) {
        long uid = ordinaryUserSupport.requireOrdinaryUserId();
        return R.ok(integralAccountService.getBalance(uid));
    }

    @GetMapping("/records")
    @Operation(summary = "积分流水（按时间倒序，最多100条）")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "jwt token", required = true, in = ParameterIn.HEADER)
    public R<List<IntegralRecordItemVO>> records(@RequestHeader(HttpConstants.AUTHENTICATION) String token) {
        long uid = ordinaryUserSupport.requireOrdinaryUserId();
        return R.ok(integralAccountService.listRecentRecords(uid));
    }
}
