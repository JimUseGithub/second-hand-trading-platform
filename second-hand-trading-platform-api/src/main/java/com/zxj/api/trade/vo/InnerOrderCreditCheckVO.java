package com.zxj.api.trade.vo;

import lombok.Data;

/**
 * 订单评价前校验结果（trade -> user-center）。
 */
@Data
public class InnerOrderCreditCheckVO {

    private String orderId;

    private String raterId;

    private String rateeId;

    private Integer status;
}
