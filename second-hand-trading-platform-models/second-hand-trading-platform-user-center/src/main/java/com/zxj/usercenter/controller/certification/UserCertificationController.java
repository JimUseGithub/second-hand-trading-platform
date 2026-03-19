package com.zxj.usercenter.controller.certification;

import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.controller.BaseController;
import com.zxj.common.core.domain.R;
import com.zxj.usercenter.domain.certification.dto.UserCertificationSubmitDTO;
import com.zxj.usercenter.domain.certification.vo.UserCertificationDetailVO;
import com.zxj.usercenter.domain.certification.vo.UserCertificationStatusVO;
import com.zxj.usercenter.service.certification.IUserCertificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/certification")
@Tag(name = "实名认证", description = "用户实名认证相关接口")
@Slf4j
@RequiredArgsConstructor
@Validated
public class UserCertificationController extends BaseController {

    private final IUserCertificationService certificationService;

    @PostMapping("/submit")
    @Operation(summary = "提交实名认证", description = "提交学号、姓名、学生证照片路径进行实名认证")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "jwt token", required = true, in = ParameterIn.HEADER)
    @ApiResponse(responseCode = "1000", description = "操作成功")
    @ApiResponse(responseCode = "2000", description = "服务繁忙请稍后重试")
    @ApiResponse(responseCode = "3001", description = "未授权")
    @ApiResponse(responseCode = "3002", description = "参数校验失败")
    public R<Void> submit(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                          @Valid @RequestBody UserCertificationSubmitDTO dto) {
        log.info("接收到实名认证提交请求");
        return toR(certificationService.submit(token, dto));
    }

    @GetMapping("/status")
    @Operation(summary = "查询实名认证状态", description = "查询当前登录用户实名认证状态")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "jwt token", required = true, in = ParameterIn.HEADER)
    @ApiResponse(responseCode = "1000", description = "操作成功")
    @ApiResponse(responseCode = "2000", description = "服务繁忙请稍后重试")
    @ApiResponse(responseCode = "3001", description = "未授权")
    public R<UserCertificationStatusVO> status(@RequestHeader(HttpConstants.AUTHENTICATION) String token) {
        return R.ok(certificationService.status(token));
    }

    @GetMapping("/detail")
    @Operation(summary = "查询实名认证详情", description = "查询当前登录用户实名认证详情")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "jwt token", required = true, in = ParameterIn.HEADER)
    @ApiResponse(responseCode = "1000", description = "操作成功")
    @ApiResponse(responseCode = "2000", description = "服务繁忙请稍后重试")
    @ApiResponse(responseCode = "3001", description = "未授权")
    @ApiResponse(responseCode = "3003", description = "资源不存在")
    public R<UserCertificationDetailVO> detail(@RequestHeader(HttpConstants.AUTHENTICATION) String token) {
        return R.ok(certificationService.detail(token));
    }
}

