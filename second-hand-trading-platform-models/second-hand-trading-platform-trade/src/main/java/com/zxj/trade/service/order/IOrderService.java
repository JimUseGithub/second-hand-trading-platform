package com.zxj.trade.service.order;

import com.zxj.common.core.domain.vo.PageVO;
import com.zxj.api.trade.vo.InnerOrderCreditCheckVO;
import com.zxj.api.trade.vo.OrderDetailVO;
import com.zxj.api.trade.vo.OrderListItemVO;
import com.zxj.api.trade.dto.InnerOrderPageQueryDTO;
import com.zxj.trade.domain.order.dto.OrderCreateDTO;
import com.zxj.trade.domain.order.dto.OrderListQueryDTO;

public interface IOrderService {

    /**
     * 积分下单：校验 + 创建订单 + 冻结积分 + 商品置为已下单，同一事务。
     */
    String placeOrder(String authorizationHeader, long buyerId, OrderCreateDTO dto);

    PageVO<OrderListItemVO> pageMyOrders(long userId, OrderListQueryDTO query);

    PageVO<OrderListItemVO> pageAdminOrders(InnerOrderPageQueryDTO query);

    OrderDetailVO detail(long userId, Long orderId);

    OrderDetailVO detailAdmin(Long orderId);

    /**
     * 买家确认收货：订单完成 + 买家解冻划出 + 卖家入账 + 双方流水，同一事务。
     */
    void confirmReceipt(String authorizationHeader, long buyerId, Long orderId);

    /**
     * 订单评价前校验：订单必须已完成，且 rater 为买家或卖家。
     */
    InnerOrderCreditCheckVO validateForCredit(Long orderId, Long raterId);
}
