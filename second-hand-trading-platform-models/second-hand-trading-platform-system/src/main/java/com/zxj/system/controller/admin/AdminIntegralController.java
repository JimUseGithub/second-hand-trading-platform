package com.zxj.system.controller.admin;

import cn.hutool.core.util.StrUtil;
import com.zxj.api.trade.client.TradeIntegralFeignClient;
import com.zxj.api.trade.dto.InnerIntegralBatchBalanceDTO;
import com.zxj.api.trade.dto.InnerIntegralManualAdjustDTO;
import com.zxj.api.trade.dto.InnerIntegralRecordsPageQueryDTO;
import com.zxj.api.trade.vo.IntegralBalanceVO;
import com.zxj.api.trade.vo.IntegralRecordItemVO;
import com.zxj.api.user.client.UserManagementFeignClient;
import com.zxj.api.user.dto.UserAdminQueryDTO;
import com.zxj.api.user.vo.UserAdminListVO;
import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import com.zxj.common.core.domain.vo.PageVO;
import com.zxj.common.core.enums.ResultCode;
import com.zxj.system.domain.admin.vo.AdminIntegralUserItemVO;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/integral")
@Tag(name = "管理端-积分", description = "积分管理（查询/调整，转发 trade-service）")
@RequiredArgsConstructor
@Validated
public class AdminIntegralController {

    private final TradeIntegralFeignClient tradeIntegralFeignClient;
    private final UserManagementFeignClient userManagementFeignClient;
    private final SysOperationRecorder sysOperationRecorder;

    @PostMapping("/adjust")
    @Operation(summary = "手动调整用户积分")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<Void> adjust(@RequestHeader(value = HttpConstants.AUTHENTICATION, required = false) String token,
                          @Valid @RequestBody InnerIntegralManualAdjustDTO dto) {
        String auth = resolveAuthorization(token);
        R<Void> r = tradeIntegralFeignClient.manualAdjust(auth, dto);
        if (r != null && r.getCode() == ResultCode.SUCCESS.getCode()) {
            sysOperationRecorder.record(SysAuditOperation.INTEGRAL_MANUAL,
                    "userId=" + dto.getUserId() + ",amount=" + dto.getAmount() + ",remark=" + dto.getRemark());
        }
        return r;
    }

    @GetMapping("/user/list")
    @Operation(summary = "用户积分列表（用户ID、用户名、积分余额）")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<PageVO<AdminIntegralUserItemVO>> userList(@RequestHeader(value = HttpConstants.AUTHENTICATION, required = false) String token,
                                                       @Valid UserAdminQueryDTO query) {
        String auth = resolveAuthorization(token);
        R<PageVO<UserAdminListVO>> usersResp = userManagementFeignClient.page(auth, query);
        if (usersResp == null || usersResp.getCode() != ResultCode.SUCCESS.getCode() || usersResp.getData() == null) {
            return R.fail(ResultCode.ERROR);
        }
        PageVO<UserAdminListVO> userPage = usersResp.getData();
        List<UserAdminListVO> users = userPage.getList();
        if (users == null || users.isEmpty()) {
            // 保留 user-service 的 total/pages（含「无数据」与「页码超出」）
            return R.ok(new PageVO<>(userPage.getTotal(), userPage.getPages(), Collections.emptyList()));
        }
        List<Long> userIds = new ArrayList<>();
        for (UserAdminListVO u : users) {
            if (u == null || u.getUserId() == null) {
                continue;
            }
            try {
                userIds.add(Long.valueOf(u.getUserId()));
            } catch (NumberFormatException ignored) {
            }
        }
        Map<String, IntegralBalanceVO> balanceMap = Collections.emptyMap();
        if (!userIds.isEmpty()) {
            InnerIntegralBatchBalanceDTO dto = new InnerIntegralBatchBalanceDTO();
            dto.setUserIds(userIds);
            R<Map<String, IntegralBalanceVO>> balResp = tradeIntegralFeignClient.batchBalance(auth, dto);
            if (balResp != null && balResp.getCode() == ResultCode.SUCCESS.getCode() && balResp.getData() != null) {
                balanceMap = balResp.getData();
            }
        }
        List<AdminIntegralUserItemVO> list = new ArrayList<>();
        for (UserAdminListVO u : users) {
            if (u == null) {
                continue;
            }
            AdminIntegralUserItemVO vo = new AdminIntegralUserItemVO();
            vo.setUserId(u.getUserId());
            vo.setName(u.getName());
            IntegralBalanceVO bal = u.getUserId() == null ? null : balanceMap.get(u.getUserId());
            vo.setBalance(bal == null || bal.getBalance() == null ? 0 : bal.getBalance());
            list.add(vo);
        }
        return R.ok(new PageVO<>(userPage.getTotal(), userPage.getPages(), list));
    }

    @GetMapping("/records")
    @Operation(summary = "积分流水查询（按用户ID筛选）")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<PageVO<IntegralRecordItemVO>> records(@RequestHeader(value = HttpConstants.AUTHENTICATION, required = false) String token,
                                                   @Valid InnerIntegralRecordsPageQueryDTO query) {
        String auth = resolveAuthorization(token);
        return tradeIntegralFeignClient.adminRecords(auth, query);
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
