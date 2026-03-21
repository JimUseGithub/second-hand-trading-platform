package com.zxj.trade.domain.goods.dto;

import com.zxj.common.core.domain.qo.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "后台商品分页查询")
public class InnerGoodsPageQueryDTO extends PageQuery {

    private Long categoryId;
    private String keyword;
    @Schema(description = "0上架 1下架 2已下单")
    private Integer status;
    @Schema(description = "1普通 2官方")
    private Integer source;
    private Long sellerId;
}
