package com.zxj.api.trade.dto;

import com.zxj.common.core.domain.qo.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "管理端订单分页")
public class InnerOrderPageQueryDTO extends PageQuery {

    @Schema(description = "订单状态：0-待确认收货，1-已完成；不传则全部")
    private Integer status;
}
