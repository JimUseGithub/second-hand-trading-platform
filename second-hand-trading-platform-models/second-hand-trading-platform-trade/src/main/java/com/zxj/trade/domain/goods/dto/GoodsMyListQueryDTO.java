package com.zxj.trade.domain.goods.dto;

import com.zxj.common.core.domain.qo.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "我的商品列表")
public class GoodsMyListQueryDTO extends PageQuery {

    @Schema(description = "商品状态：0-上架，1-已下架，2-已下单；不传则全部")
    private Integer status;
}
