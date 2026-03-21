package com.zxj.trade.domain.goods.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 商品表 tb_goods
 */
@TableName("tb_goods")
@Data
public class Goods {

    public static final int STATUS_ON_SHELF = 0;
    public static final int STATUS_OFF_SHELF = 1;
    public static final int STATUS_ORDERED = 2;

    /** 1-普通用户 2-平台官方 */
    public static final int SOURCE_USER = 1;
    public static final int SOURCE_OFFICIAL = 2;

    @TableId(value = "goods_id", type = IdType.ASSIGN_ID)
    private Long goodsId;

    private Long sellerId;

    private Long categoryId;

    private String title;

    private Integer conditionLevel;

    private Integer price;

    private String detail;

    private Integer tradeType;

    private Integer status;

    /**
     * 商品来源：1-普通用户，2-平台官方
     */
    private Integer source;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
