package com.zxj.api.trade.vo;

import lombok.Data;

/**
 * 订单评价前校验结果（trade -> user-center）。
 */
@Data
public class InnerOrderCreditCheckVO {

    private Long orderId;

    private Long raterId;

    private Long rateeId;

    private Integer status;
}
