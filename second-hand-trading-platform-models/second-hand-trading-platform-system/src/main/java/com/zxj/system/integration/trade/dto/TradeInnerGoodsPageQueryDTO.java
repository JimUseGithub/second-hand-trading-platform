package com.zxj.system.integration.trade.dto;

import com.zxj.common.core.domain.qo.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class TradeInnerGoodsPageQueryDTO extends PageQuery {
    private Long categoryId;
    private String keyword;
    private Integer status;
    private Integer source;
    private Long sellerId;
}
