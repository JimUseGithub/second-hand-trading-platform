package com.zxj.trade.domain.goods.dto;

import com.zxj.common.core.domain.qo.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "商品列表查询（公开，仅上架）")
public class GoodsPublicListQueryDTO extends PageQuery {

    @Schema(description = "分类筛选")
    private Long categoryId;

    @Schema(description = "标题关键词（模糊）")
    private String keyword;
}
