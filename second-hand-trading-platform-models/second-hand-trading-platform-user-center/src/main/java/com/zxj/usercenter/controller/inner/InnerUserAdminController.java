package com.zxj.usercenter.controller.inner;

import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import com.zxj.common.core.domain.cache.LoginUserCache;
import com.zxj.common.core.domain.vo.PageVO;
import com.zxj.common.core.enums.ResultCode;
import com.zxj.common.core.enums.UserIdentity;
import com.zxj.common.security.exception.ServiceException;
import com.zxj.common.security.service.TokenService;
import com.zxj.usercenter.domain.admin.dto.UserAdminQueryDTO;
import com.zxj.usercenter.domain.admin.dto.UserCertificationAuditDTO;
import com.zxj.usercenter.domain.admin.dto.UserStatusUpdateDTO;
import com.zxj.api.user.vo.UserStatsOverviewVO;
import com.zxj.usercenter.domain.admin.vo.UserAdminListVO;
import com.zxj.usercenter.domain.admin.vo.UserCertificationVO;
import com.zxj.usercenter.service.admin.IUserAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/inner/user")
@Tag(name = "用户管理（供管理员调用）", description = "用户中心服务内部管理接口")
@Slf4j
@RequiredArgsConstructor
@Validated
public class InnerUserAdminController {

    private final IUserAdminService userAdminService;
    private final TokenService tokenService;

    @GetMapping("/stats/overview")
    @Operation(summary = "数据统计概览（用户数）")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "jwt token", required = true, in = ParameterIn.HEADER)
    public R<UserStatsOverviewVO> statsOverview(@RequestHeader(HttpConstants.AUTHENTICATION) String token) {
        assertAdmin(token);
        return R.ok(userAdminService.statsOverview());
    }

    @GetMapping("/page")
    @Operation(summary = "用户分页列表")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "jwt token", required = true, in = ParameterIn.HEADER)
    public R<PageVO<UserAdminListVO>> page(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                                          @Valid UserAdminQueryDTO queryDTO) {
        assertAdmin(token);
        return R.ok(userAdminService.page(queryDTO));
    }

    @GetMapping("/certification/{userId}")
    @Operation(summary = "实名认证详情")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "jwt token", required = true, in = ParameterIn.HEADER)
    public R<UserCertificationVO> certificationDetail(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                                                     @PathVariable Long userId) {
        assertAdmin(token);
        return R.ok(userAdminService.certificationDetail(userId));
    }

    @PutMapping("/status")
    @Operation(summary = "更新用户状态（禁用/启用）")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "jwt token", required = true, in = ParameterIn.HEADER)
    public R<Void> updateStatus(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                               @Valid @RequestBody UserStatusUpdateDTO dto) {
        assertAdmin(token);
        return userAdminService.updateStatus(dto) ? R.ok() : R.fail();
    }

    @PutMapping("/certification/audit")
    @Operation(summary = "审核实名认证（通过/驳回）")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "jwt token", required = true, in = ParameterIn.HEADER)
    public R<Void> auditCertification(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                                      @Valid @RequestBody UserCertificationAuditDTO dto) {
        assertAdmin(token);
        return userAdminService.auditCertification(dto) ? R.ok() : R.fail();
    }

    private void assertAdmin(String token) {
        // token 参数在这里不再触发二次解析；统一从 ThreadLocal 读取上下文
        LoginUserCache loginUserCache = tokenService.getLoginUserCacheFromContext();
        if (loginUserCache == null || loginUserCache.getIdentity() == null) {
            throw new ServiceException(ResultCode.FAILED_UNAUTHORIZED);
        }
        if (!UserIdentity.ADMIN.getValue().equals(loginUserCache.getIdentity())) {
            throw new ServiceException(ResultCode.FAILED_UNAUTHORIZED);
        }
    }
}

