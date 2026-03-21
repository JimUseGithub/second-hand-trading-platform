package com.zxj.system.integration.trade.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class TradeGoodsDetailVO {
    private Long goodsId;
    private Long sellerId;
    private Long categoryId;
    private String categoryName;
    private String title;
    private Integer conditionLevel;
    private Integer price;
    private String detail;
    private Integer tradeType;
    private Integer status;
    private Integer source;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private List<String> images;
}
