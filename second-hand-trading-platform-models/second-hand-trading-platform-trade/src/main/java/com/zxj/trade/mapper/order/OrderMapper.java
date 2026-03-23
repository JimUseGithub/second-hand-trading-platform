package com.zxj.trade.mapper.order;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zxj.trade.domain.order.entity.TradeOrder;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper extends BaseMapper<TradeOrder> {
}
