package com.zxj.common.core.domain.qo;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(description = "分页查询条件")
@Accessors(chain = true)
public class PageQuery implements Serializable {
    @Serial
    private static final long serialVersionUID = -8531552656697305109L;

    public static final Integer DEFAULT_PAGE_SIZE = 20;
    public static final Integer DEFAULT_PAGE_NUM = 1;

    /**
     * 页码
     */
    @Schema(description = "页码")
    @Min(value = 1, message = "页码不能小于1")
    private Integer pageNo = DEFAULT_PAGE_NUM;

    /**
     * 页面大小
     */
    @Schema(description = "页面大小")
    @Min(value = 1, message = "每页查询数量不能小于1")
    private Integer pageSize = DEFAULT_PAGE_SIZE;


}