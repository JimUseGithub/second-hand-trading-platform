package com.zxj.trade.domain.goods.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "商品列表项")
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
