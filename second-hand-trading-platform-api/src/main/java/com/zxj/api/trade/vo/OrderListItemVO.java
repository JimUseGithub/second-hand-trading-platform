package com.zxj.api.trade.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "订单列表项")
public class OrderListItemVO {

    private Long orderId;
    private Long goodsId;
    private String goodsTitle;
    private String coverImage;
    private Integer price;
    private Integer status;
    private Integer tradeType;
    private Long buyerId;
    private Long sellerId;
    private LocalDateTime createTime;
    private LocalDateTime confirmTime;
}
