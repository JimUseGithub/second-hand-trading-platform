package com.zxj.usercenter.controller.user;

import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.controller.BaseController;
import com.zxj.common.core.domain.R;
import com.zxj.common.core.enums.ResultCode;
import com.zxj.usercenter.domain.user.dto.UserLoginDTO;
import com.zxj.usercenter.domain.user.dto.UserRegisterDTO;
import com.zxj.usercenter.domain.user.vo.LoginUserVO;
import com.zxj.usercenter.domain.user.vo.UserLoginVO;
import com.zxj.usercenter.service.user.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@Tag(name = "用户端接口", description = "用户端登录注册注销接口")
@Slf4j
@RequiredArgsConstructor
@Validated
public class UserController extends BaseController {

    private final IUserService userService;

    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "用户注册")
    @ApiResponse(responseCode = "1000", description = "操作成功")
    @ApiResponse(responseCode = "2000", description = "服务繁忙请稍后重试")
    @ApiResponse(responseCode = "3002", description = "参数校验失败")
    @ApiResponse(responseCode = "3101", description = "用户已存在")
    public R<Void> register(@Valid @RequestBody UserRegisterDTO userRegisterDTO) {
        log.info("接收到用户注册请求: {}", userRegisterDTO.getStudentId());
        if (!userRegisterDTO.getPassword().equals(userRegisterDTO.getConfirmPassword())) {
            return R.fail(ResultCode.FAILED_PARAMS_VALIDATE.getCode(), "两次输入的密码不一致");
        }
        return this.toR(userService.register(userRegisterDTO));
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "学号/邮箱 + 密码登录")
    @ApiResponse(responseCode = "1000", description = "操作成功")
    @ApiResponse(responseCode = "2000", description = "服务繁忙请稍后重试")
    @ApiResponse(responseCode = "3102", description = "用户不存在")
    @ApiResponse(responseCode = "3103", description = "账号或密码错误")
    @ApiResponse(responseCode = "3104", description = "您已被列入黑名单, 请联系管理员.")
    public R<UserLoginVO> login(@Valid @RequestBody UserLoginDTO userLoginDTO) {
        log.info("接收到用户登录请求: {}", userLoginDTO.getAccount());
        return R.ok(userService.login(userLoginDTO));
    }

    @DeleteMapping("/logout")
    @Operation(summary = "用户退出登录", description = "退出登录, 依据token删除redis缓存")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "请求头token信息", required = true, in = ParameterIn.HEADER)
    @ApiResponse(responseCode = "1000", description = "操作成功")
    @ApiResponse(responseCode = "2000", description = "服务繁忙请稍后重试")
    public R<Void> logout(@RequestHeader(HttpConstants.AUTHENTICATION) String token) {
        log.info("接收到用户退出登录请求");
        return toR(userService.logout(token));
    }

    @GetMapping("/info")
    @Operation(summary = "从token中获取用户登录信息")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "jwt token", required = true,  in = ParameterIn.HEADER)
    @ApiResponse(responseCode = "1000", description = "操作成功")
    @ApiResponse(responseCode = "2000", description = "服务繁忙请稍后重试")
    @ApiResponse(responseCode = "3001", description = "未授权")
    public R<LoginUserVO> info(@RequestHeader(HttpConstants.AUTHENTICATION) String token) {
        log.info("接收到获取用户信息请求, 请求参数：{}", token);
        return R.ok(userService.info(token));
    }
}
