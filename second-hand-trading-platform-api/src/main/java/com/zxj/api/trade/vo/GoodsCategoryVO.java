package com.zxj.api.trade.vo;

import lombok.Data;

@Data
public class GoodsCategoryVO {

    private Long categoryId;
    private String name;
    /** 排序，越小越靠前 */
    private Integer sort;
}
