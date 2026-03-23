package com.zxj.trade.domain.order.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 订单表 tb_order
 */
@TableName("tb_order")
@Data
public class TradeOrder {

    /** 待确认收货 */
    public static final int STATUS_PENDING_CONFIRM = 0;
    /** 已完成 */
    public static final int STATUS_COMPLETED = 1;

    @TableId(value = "order_id", type = IdType.ASSIGN_ID)
    private Long orderId;

    private Long goodsId;

    private Long buyerId;

    private Long sellerId;

    private Integer price;

    private Integer status;

    private Integer tradeType;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    private LocalDateTime confirmTime;
}
