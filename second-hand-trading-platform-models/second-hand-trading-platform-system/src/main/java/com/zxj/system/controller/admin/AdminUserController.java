package com.zxj.system.controller.admin;

import cn.hutool.core.util.StrUtil;
import com.zxj.api.user.client.UserManagementFeignClient;
import com.zxj.api.user.dto.UserAdminQueryDTO;
import com.zxj.api.user.dto.UserCertificationAuditDTO;
import com.zxj.api.user.dto.UserStatusUpdateDTO;
import com.zxj.api.user.vo.UserAdminListVO;
import com.zxj.api.user.vo.UserCertificationVO;
import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import com.zxj.common.core.domain.vo.PageVO;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@RestController
@RequestMapping("/user")
@Tag(name = "管理端-用户", description = "转发 user-service 用户/实名管理")
@RequiredArgsConstructor
@Validated
public class AdminUserController {

    private final UserManagementFeignClient userManagementFeignClient;
    private final SysOperationRecorder sysOperationRecorder;

    @GetMapping("/page")
    @Operation(summary = "用户分页")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<PageVO<UserAdminListVO>> page(@RequestHeader(value = HttpConstants.AUTHENTICATION, required = false) String token,
                                         @Valid UserAdminQueryDTO query) {
        return userManagementFeignClient.page(resolveAuthorization(token), query);
    }

    @GetMapping("/certification/{userId}")
    @Operation(summary = "实名认证详情")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<UserCertificationVO> certificationDetail(
            @RequestHeader(value = HttpConstants.AUTHENTICATION, required = false) String token,
            @PathVariable Long userId) {
        return userManagementFeignClient.certificationDetail(resolveAuthorization(token), userId);
    }

    @PutMapping("/status")
    @Operation(summary = "禁用/启用用户")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<Void> updateStatus(@RequestHeader(value = HttpConstants.AUTHENTICATION, required = false) String token,
                                @Valid @RequestBody UserStatusUpdateDTO dto) {
        String auth = resolveAuthorization(token);
        R<Void> r = userManagementFeignClient.updateStatus(auth, dto);
        if (r != null && r.getCode() == ResultCode.SUCCESS.getCode()) {
            sysOperationRecorder.record(SysAuditOperation.USER_STATUS,
                    "userId=" + dto.getUserId() + ",status=" + dto.getStatus());
        }
        return r;
    }

    @PutMapping("/certification/audit")
    @Operation(summary = "实名认证审核")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<Void> auditCertification(@RequestHeader(value = HttpConstants.AUTHENTICATION, required = false) String token,
                                      @Valid @RequestBody UserCertificationAuditDTO dto) {
        String auth = resolveAuthorization(token);
        R<Void> r = userManagementFeignClient.auditCertification(auth, dto);
        if (r != null && r.getCode() == ResultCode.SUCCESS.getCode()) {
            sysOperationRecorder.record(SysAuditOperation.CERTIFICATION_AUDIT,
                    "userId=" + dto.getUserId() + ",auditStatus=" + dto.getAuditStatus()
                            + (dto.getAuditReason() != null ? ",reason=" + dto.getAuditReason() : ""));
        }
        return r;
    }

    private String resolveAuthorization(String authorizationHeader) {
        if (StrUtil.isNotBlank(authorizationHeader)) {
            return authorizationHeader;
        }
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return null;
        }
        return attrs.getRequest().getHeader(HttpConstants.AUTHENTICATION);
    }
}
