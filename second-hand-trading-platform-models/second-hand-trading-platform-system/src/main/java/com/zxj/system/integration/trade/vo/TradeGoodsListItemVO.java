package com.zxj.system.integration.trade.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TradeGoodsListItemVO {
    private Long goodsId;
    private Long categoryId;
    private String categoryName;
    private String title;
    private Integer conditionLevel;
    private Integer price;
    private Integer tradeType;
    private Integer status;
    private Integer source;
    private String coverImage;
    private LocalDateTime createTime;
}
