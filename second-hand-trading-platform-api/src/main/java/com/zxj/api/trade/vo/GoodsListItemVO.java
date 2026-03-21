package com.zxj.api.trade.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class GoodsListItemVO {

    private Long goodsId;
    private Long categoryId;
    private String categoryName;
    private String title;
    private Integer conditionLevel;
    private Integer price;
    private Integer tradeType;
    private Integer status;
    private Integer source;
    /** 封面图（sort 最小的一张） */
    private String coverImage;
    private LocalDateTime createTime;
}
