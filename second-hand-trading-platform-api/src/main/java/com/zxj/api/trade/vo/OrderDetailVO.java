package com.zxj.api.trade.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "订单详情")
public class OrderDetailVO {

    private String orderId;
    private String goodsId;
    private String buyerId;
    private String sellerId;
    private Integer price;
    private Integer status;
    private Integer tradeType;
    private LocalDateTime createTime;
    private LocalDateTime confirmTime;

    @Schema(description = "商品标题")
    private String title;
    @Schema(description = "分类名称")
    private String categoryName;
    @Schema(description = "成色")
    private Integer conditionLevel;
    @Schema(description = "详情")
    private String detail;
    @Schema(description = "商品图片")
    private List<String> images;
}
