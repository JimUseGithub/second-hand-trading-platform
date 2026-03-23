package com.zxj.usercenter.domain.credit.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreditSubmitDTO {

    @NotNull(message = "订单id不能为空")
    private Long orderId;

    /** 1-好评 2-差评 */
    @NotNull(message = "评价类型不能为空")
    @Min(value = 1, message = "评价类型非法")
    @Max(value = 2, message = "评价类型非法")
    private Integer type;
}
