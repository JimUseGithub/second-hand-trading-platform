 package com.zxj.usercenter.controller.credit;

import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.controller.BaseController;
import com.zxj.common.core.domain.R;
import com.zxj.usercenter.domain.credit.dto.CreditSubmitDTO;
import com.zxj.usercenter.domain.credit.vo.CreditRecordVO;
import com.zxj.usercenter.domain.credit.vo.CreditScoreVO;
import com.zxj.usercenter.service.credit.ICreditService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/credit")
@Tag(name = "信用体系", description = "信用分查询、订单评价与记录")
@RequiredArgsConstructor
public class CreditController extends BaseController {

    private final ICreditService creditService;

    @GetMapping("/score")
    @Operation(summary = "我的信用分")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "jwt token", required = true, in = ParameterIn.HEADER)
    public R<CreditScoreVO> score(@RequestHeader(HttpConstants.AUTHENTICATION) String token) {
        return R.ok(creditService.score(token));
    }

    @PostMapping("/submit")
    @Operation(summary = "提交评价（订单已完成，且同一订单每人仅一次）")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "jwt token", required = true, in = ParameterIn.HEADER)
    public R<Void> submit(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                          @Valid @RequestBody CreditSubmitDTO dto) {
        return toR(creditService.submit(token, dto));
    }

    @GetMapping("/records")
    @Operation(summary = "我的被评价记录（时间倒序，最多100条）")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "jwt token", required = true, in = ParameterIn.HEADER)
    public R<List<CreditRecordVO>> records(@RequestHeader(HttpConstants.AUTHENTICATION) String token) {
        return R.ok(creditService.records(token));
    }
}
