package com.zxj.api.trade.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "积分流水项")
public class IntegralRecordItemVO {

    private String id;

    @Schema(description = "类型：1-实名赠送 2-交易收入 3-交易支出 4-手动调整")
    private Integer type;

    @Schema(description = "变动积分（正增负减）")
    private Integer amount;

    @Schema(description = "变动后可用余额")
    private Integer balance;

    private String remark;

    private LocalDateTime createTime;
}
