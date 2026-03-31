package com.zxj.trade.controller.inner;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.zxj.api.trade.dto.InnerIntegralBatchBalanceDTO;
import com.zxj.api.trade.dto.InnerIntegralManualAdjustDTO;
import com.zxj.api.trade.dto.InnerIntegralRecordsPageQueryDTO;
import com.zxj.api.trade.vo.IntegralBalanceVO;
import com.zxj.api.trade.vo.IntegralRecordItemVO;
import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import com.zxj.common.core.domain.vo.PageVO;
import com.zxj.common.core.enums.ResultCode;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.zxj.trade.domain.integral.entity.IntegralRecord;
import com.zxj.trade.domain.integral.entity.UserIntegral;
import com.zxj.trade.mapper.integral.IntegralRecordMapper;
import com.zxj.trade.mapper.integral.UserIntegralMapper;
import com.zxj.trade.service.integral.IIntegralService;
import com.zxj.trade.support.AdminAuthSupport;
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

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/inner/integral")
@Tag(name = "积分内部接口", description = "trade-service 内部接口")
@RequiredArgsConstructor
@Validated
public class InnerIntegralController {

    private final IIntegralService integralService;
    private final AdminAuthSupport adminAuthSupport;
    private final UserIntegralMapper userIntegralMapper;
    private final IntegralRecordMapper integralRecordMapper;

    @PostMapping("/certification/reward")
    @Operation(summary = "实名认证通过赠送初始积分（1000）")
    public R<Void> grantCertificationReward(@RequestParam Long userId) {
        return integralService.grantCertificationReward(userId) ? R.ok() : R.fail(ResultCode.FAILED);
    }

    @PostMapping("/admin/adjust")
    @Operation(summary = "管理端手动调整积分")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt", required = true, in = ParameterIn.HEADER)
    public R<Void> manualAdjust(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                                @Valid @RequestBody InnerIntegralManualAdjustDTO dto) {
        adminAuthSupport.assertAdmin();
        integralService.manualAdjust(dto.getUserId(), dto.getAmount(), dto.getRemark());
        return R.ok();
    }

    @PostMapping("/admin/balance/batch")
    @Operation(summary = "管理端批量查询用户积分余额")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt", required = true, in = ParameterIn.HEADER)
    public R<Map<String, IntegralBalanceVO>> batchBalance(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                                                          @Valid @RequestBody InnerIntegralBatchBalanceDTO dto) {
        adminAuthSupport.assertAdmin();
        List<Long> userIds = dto.getUserIds();
        Map<String, IntegralBalanceVO> result = new HashMap<>();
        if (userIds == null || userIds.isEmpty()) {
            return R.ok(result);
        }
        // default 0 for missing accounts
        for (Long uid : userIds) {
            if (uid == null) {
                continue;
            }
            IntegralBalanceVO b = new IntegralBalanceVO();
            b.setBalance(0);
            b.setFrozenBalance(0);
            result.put(String.valueOf(uid), b);
        }
        List<UserIntegral> rows = userIntegralMapper.selectList(
                Wrappers.<UserIntegral>lambdaQuery().in(UserIntegral::getUserId, userIds)
        );
        if (rows != null) {
            for (UserIntegral acc : rows) {
                if (acc == null || acc.getUserId() == null) {
                    continue;
                }
                IntegralBalanceVO b = new IntegralBalanceVO();
                b.setBalance(acc.getBalance() == null ? 0 : acc.getBalance());
                b.setFrozenBalance(acc.getFrozenBalance() == null ? 0 : acc.getFrozenBalance());
                result.put(String.valueOf(acc.getUserId()), b);
            }
        }
        return R.ok(result);
    }

    @GetMapping("/admin/records")
    @Operation(summary = "管理端积分流水查询（按用户ID筛选）")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt", required = true, in = ParameterIn.HEADER)
    public R<PageVO<IntegralRecordItemVO>> adminRecords(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                                                        @Valid InnerIntegralRecordsPageQueryDTO query) {
        adminAuthSupport.assertAdmin();
        PageHelper.startPage(query.getPageNo(), query.getPageSize());
        List<IntegralRecord> rows = integralRecordMapper.selectList(
                Wrappers.<IntegralRecord>lambdaQuery()
                        .eq(IntegralRecord::getUserId, query.getUserId())
                        .orderByDesc(IntegralRecord::getCreateTime)
        );
        PageInfo<IntegralRecord> pi = new PageInfo<>(rows);
        long total = pi.getTotal();
        int pageSize = pi.getPageSize();
        if (total <= 0) {
            return R.ok(PageVO.empty());
        }
        if (rows == null || rows.isEmpty()) {
            return R.ok(PageVO.of(Collections.emptyList(), total, pageSize));
        }
        List<IntegralRecordItemVO> vos = rows.stream().map(r -> {
            IntegralRecordItemVO vo = BeanUtil.copyProperties(r, IntegralRecordItemVO.class);
            vo.setId(r.getId() == null ? null : String.valueOf(r.getId()));
            return vo;
        }).toList();
        return R.ok(PageVO.of(vos, total, pageSize));
    }
}
