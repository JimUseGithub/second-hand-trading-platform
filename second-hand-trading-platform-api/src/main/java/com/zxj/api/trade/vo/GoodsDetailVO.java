package com.zxj.api.trade.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class GoodsDetailVO {

    private String goodsId;
    private String sellerId;
    private String categoryId;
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
    /** 图片路径（按 sort 升序） */
    private List<String> images;
}
