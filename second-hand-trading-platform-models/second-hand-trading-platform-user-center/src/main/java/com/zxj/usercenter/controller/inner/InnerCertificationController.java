package com.zxj.usercenter.controller.inner;

import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import com.zxj.usercenter.service.certification.IUserCertificationService;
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
@RequestMapping("/inner/certification")
@Tag(name = "实名认证（内部接口）", description = "供其他服务调用的实名认证接口")
@RequiredArgsConstructor
public class InnerCertificationController {

    private final IUserCertificationService certificationService;

    @GetMapping("/certified")
    @Operation(summary = "当前登录用户是否已实名认证")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "jwt token", required = true, in = ParameterIn.HEADER)
    public R<Boolean> certified(@RequestHeader(HttpConstants.AUTHENTICATION) String token) {
        return R.ok(certificationService.certifiedByToken(token));
    }
}

