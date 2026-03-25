package com.zxj.system.domain.admin.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理端首页数据概览（聚合 user-service + trade-service）。
 */
@Data
@Schema(description = "管理端数据概览")
public class AdminDashboardOverviewVO {

    @Schema(description = "注册用户总数")
    private String userTotal;

    @Schema(description = "商品总数")
    private String goodsTotal;

    @Schema(description = "订单总数")
    private String orderTotal;

    @Schema(description = "积分流水总条数")
    private String integralRecordTotal;

    @Schema(description = "当日新增积分流水条数")
    private String integralRecordTodayCount;

    @Schema(description = "当日流水积分变动净值（各条 amount 求和）")
    private String integralNetAmountToday;
}
