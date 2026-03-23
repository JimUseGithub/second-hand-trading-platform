package com.zxj.trade.domain.integral;

/**
 * 对齐 init.sql：tb_integral_record.type
 */
public final class IntegralRecordType {

    private IntegralRecordType() {
    }

    /** 实名认证赠送 */
    public static final int CERTIFICATION_REWARD = 1;
    /** 交易收入（卖家） */
    public static final int TRADE_INCOME = 2;
    /** 交易支出（买家） */
    public static final int TRADE_OUT = 3;
    /** 手动调整 */
    public static final int MANUAL_ADJUST = 4;
}
