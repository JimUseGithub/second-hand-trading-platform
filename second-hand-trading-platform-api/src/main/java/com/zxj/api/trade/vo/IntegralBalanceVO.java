package com.zxj.api.trade.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "用户积分账户余额")
public class IntegralBalanceVO {

    @Schema(description = "可用积分")
    private Integer balance;

    @Schema(description = "冻结积分（交易中）")
    private Integer frozenBalance;
}
