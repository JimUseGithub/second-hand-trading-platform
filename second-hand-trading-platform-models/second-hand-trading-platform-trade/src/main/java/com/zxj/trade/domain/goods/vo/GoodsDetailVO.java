package com.zxj.trade.domain.goods.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "商品详情")
public class GoodsDetailVO {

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

    @Schema(description = "图片路径（按 sort 升序）")
    private List<String> images;
}
