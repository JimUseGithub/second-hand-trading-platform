package com.zxj.api.trade.dto;

import com.zxj.common.core.domain.qo.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class InnerGoodsPageQueryDTO extends PageQuery {

    private Long categoryId;
    private String keyword;
    /** 0上架 1下架 2已下单 */
    private Integer status;
    /** 1普通 2官方 */
    private Integer source;
    private Long sellerId;
}
