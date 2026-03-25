package com.zxj.api.trade.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 交易域统计数据（管理端概览）。
 */
@Data
@Schema(description = "交易域统计概览")
public class TradeStatsOverviewVO {

    @Schema(description = "商品总数（tb_goods）")
    private String goodsTotal;

    @Schema(description = "订单总数（tb_order）")
    private String orderTotal;

    @Schema(description = "积分流水总条数（tb_integral_record）")
    private String integralRecordTotal;

    @Schema(description = "当日新增积分流水条数")
    private String integralRecordTodayCount;

    /**
     * 当日流水金额合计（tb_integral_record.amount 之和，可正可负）。
     */
    @Schema(description = "当日流水积分变动净值（各条 amount 求和）")
    private String integralNetAmountToday;
}
