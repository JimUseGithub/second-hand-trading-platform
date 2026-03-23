package com.zxj.api.trade.vo;

import lombok.Data;

@Data
public class GoodsCategoryVO {

    private String categoryId;
    private String name;
    /** 排序，越小越靠前 */
    private Integer sort;
}
