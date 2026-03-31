package com.zxj.trade.service.order.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.zxj.api.trade.dto.InnerOrderPageQueryDTO;
import com.zxj.api.trade.vo.InnerOrderCreditCheckVO;
import com.zxj.api.trade.vo.OrderDetailVO;
import com.zxj.api.trade.vo.OrderListItemVO;
import com.zxj.common.core.domain.vo.PageVO;
import com.zxj.common.core.enums.ResultCode;
import com.zxj.common.security.exception.ServiceException;
import com.zxj.trade.client.UserCertificationClient;
import com.zxj.trade.domain.category.entity.GoodsCategory;
import com.zxj.trade.domain.goods.entity.Goods;
import com.zxj.trade.domain.goods.entity.GoodsImage;
import com.zxj.trade.domain.integral.IntegralRecordType;
import com.zxj.trade.domain.integral.entity.IntegralRecord;
import com.zxj.trade.domain.integral.entity.UserIntegral;
import com.zxj.trade.domain.order.dto.OrderCreateDTO;
import com.zxj.trade.domain.order.dto.OrderListQueryDTO;
import com.zxj.trade.domain.order.entity.TradeOrder;
import com.zxj.trade.mapper.category.GoodsCategoryMapper;
import com.zxj.trade.mapper.goods.GoodsImageMapper;
import com.zxj.trade.mapper.goods.GoodsMapper;
import com.zxj.trade.mapper.integral.IntegralRecordMapper;
import com.zxj.trade.mapper.integral.UserIntegralMapper;
import com.zxj.trade.mapper.order.OrderMapper;
import com.zxj.trade.service.order.IOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements IOrderService {

    private static final String FOR_UPDATE = "FOR UPDATE";

    private final OrderMapper orderMapper;
    private final GoodsMapper goodsMapper;
    private final GoodsImageMapper goodsImageMapper;
    private final GoodsCategoryMapper goodsCategoryMapper;
    private final UserIntegralMapper userIntegralMapper;
    private final IntegralRecordMapper integralRecordMapper;
    private final UserCertificationClient userCertificationClient;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String placeOrder(String authorizationHeader, long buyerId, OrderCreateDTO dto) {
        userCertificationClient.assertCertified(authorizationHeader);
        Long goodsId = dto.getGoodsId();
        if (goodsId == null) {
            throw new ServiceException(ResultCode.FAILED_PARAMS_VALIDATE);
        }

        Goods goods = goodsMapper.selectOne(
                Wrappers.<Goods>lambdaQuery()
                        .eq(Goods::getGoodsId, goodsId)
                        .last(FOR_UPDATE)
        );
        if (goods == null) {
            throw new ServiceException(ResultCode.FAILED_NOT_EXISTS);
        }
        if (!Objects.equals(goods.getStatus(), Goods.STATUS_ON_SHELF)) {
            throw new ServiceException(ResultCode.FAILED_GOODS_STATUS_CONFLICT);
        }
        if (Objects.equals(goods.getSellerId(), buyerId)) {
            throw new ServiceException(ResultCode.FAILED_CANNOT_BUY_OWN_GOODS);
        }
        int price = goods.getPrice() == null ? 0 : goods.getPrice();
        if (price < 1) {
            throw new ServiceException(ResultCode.FAILED_PARAMS_VALIDATE);
        }

        freezeBuyerIntegral(buyerId, price);

        TradeOrder order = new TradeOrder();
        order.setGoodsId(goodsId);
        order.setBuyerId(buyerId);
        order.setSellerId(goods.getSellerId());
        order.setPrice(price);
        order.setStatus(TradeOrder.STATUS_PENDING_CONFIRM);
        order.setTradeType(goods.getTradeType());
        if (orderMapper.insert(order) <= 0) {
            throw new ServiceException(ResultCode.ERROR);
        }

        goods.setStatus(Goods.STATUS_ORDERED);
        if (goodsMapper.updateById(goods) <= 0) {
            throw new ServiceException(ResultCode.ERROR);
        }
        return String.valueOf(order.getOrderId());
    }

    @Override
    public PageVO<OrderListItemVO> pageMyOrders(long userId, OrderListQueryDTO query) {
        PageHelper.startPage(query.getPageNo(), query.getPageSize());
        List<TradeOrder> list;
        if ("buyer".equals(query.getSide())) {
            list = orderMapper.selectList(
                    Wrappers.<TradeOrder>lambdaQuery()
                            .eq(TradeOrder::getBuyerId, userId)
                            .eq(query.getStatus() != null, TradeOrder::getStatus, query.getStatus())
                            .orderByDesc(TradeOrder::getCreateTime)
            );
        } else {
            list = orderMapper.selectList(
                    Wrappers.<TradeOrder>lambdaQuery()
                            .eq(TradeOrder::getSellerId, userId)
                            .eq(query.getStatus() != null, TradeOrder::getStatus, query.getStatus())
                            .orderByDesc(TradeOrder::getCreateTime)
            );
        }
        PageInfo<TradeOrder> pi = new PageInfo<>(list);
        long total = pi.getTotal();
        int pageSize = pi.getPageSize();
        if (total <= 0) {
            return PageVO.empty();
        }
        if (list == null || list.isEmpty()) {
            return PageVO.of(Collections.emptyList(), total, pageSize);
        }
        List<Long> goodsIds = list.stream().map(TradeOrder::getGoodsId).distinct().toList();
        Map<Long, String> titles = loadGoodsTitleMap(goodsIds);
        Map<Long, String> covers = loadCoverMap(goodsIds);
        List<OrderListItemVO> vos = new ArrayList<>();
        for (TradeOrder o : list) {
            OrderListItemVO vo = BeanUtil.copyProperties(o, OrderListItemVO.class);
            vo.setOrderId(o.getOrderId() == null ? null : String.valueOf(o.getOrderId()));
            vo.setGoodsId(o.getGoodsId() == null ? null : String.valueOf(o.getGoodsId()));
            vo.setBuyerId(o.getBuyerId() == null ? null : String.valueOf(o.getBuyerId()));
            vo.setSellerId(o.getSellerId() == null ? null : String.valueOf(o.getSellerId()));
            vo.setGoodsTitle(titles.get(o.getGoodsId()));
            vo.setCoverImage(covers.get(o.getGoodsId()));
            vos.add(vo);
        }
        return PageVO.of(vos, total, pageSize);
    }

    @Override
    public PageVO<OrderListItemVO> pageAdminOrders(InnerOrderPageQueryDTO query) {
        PageHelper.startPage(query.getPageNo(), query.getPageSize());
        List<TradeOrder> list = orderMapper.selectList(
                Wrappers.<TradeOrder>lambdaQuery()
                        .eq(query.getStatus() != null, TradeOrder::getStatus, query.getStatus())
                        .orderByDesc(TradeOrder::getCreateTime)
        );
        PageInfo<TradeOrder> pi = new PageInfo<>(list);
        long total = pi.getTotal();
        int pageSize = pi.getPageSize();
        if (total <= 0) {
            return PageVO.empty();
        }
        if (list == null || list.isEmpty()) {
            return PageVO.of(Collections.emptyList(), total, pageSize);
        }
        List<Long> goodsIds = list.stream().map(TradeOrder::getGoodsId).distinct().toList();
        Map<Long, String> titles = loadGoodsTitleMap(goodsIds);
        Map<Long, String> covers = loadCoverMap(goodsIds);
        List<OrderListItemVO> vos = new ArrayList<>();
        for (TradeOrder o : list) {
            OrderListItemVO vo = BeanUtil.copyProperties(o, OrderListItemVO.class);
            vo.setOrderId(o.getOrderId() == null ? null : String.valueOf(o.getOrderId()));
            vo.setGoodsId(o.getGoodsId() == null ? null : String.valueOf(o.getGoodsId()));
            vo.setBuyerId(o.getBuyerId() == null ? null : String.valueOf(o.getBuyerId()));
            vo.setSellerId(o.getSellerId() == null ? null : String.valueOf(o.getSellerId()));
            vo.setGoodsTitle(titles.get(o.getGoodsId()));
            vo.setCoverImage(covers.get(o.getGoodsId()));
            vos.add(vo);
        }
        return PageVO.of(vos, total, pageSize);
    }

    @Override
    public OrderDetailVO detail(long userId, Long orderId) {
        if (orderId == null) {
            throw new ServiceException(ResultCode.FAILED_PARAMS_VALIDATE);
        }
        TradeOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new ServiceException(ResultCode.FAILED_NOT_EXISTS);
        }
        if (!Objects.equals(order.getBuyerId(), userId) && !Objects.equals(order.getSellerId(), userId)) {
            throw new ServiceException(ResultCode.FAILED_UNAUTHORIZED);
        }
        return buildOrderDetailVo(order);
    }

    @Override
    public OrderDetailVO detailAdmin(Long orderId) {
        if (orderId == null) {
            throw new ServiceException(ResultCode.FAILED_PARAMS_VALIDATE);
        }
        TradeOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new ServiceException(ResultCode.FAILED_NOT_EXISTS);
        }
        return buildOrderDetailVo(order);
    }

    private OrderDetailVO buildOrderDetailVo(TradeOrder order) {
        Goods g = goodsMapper.selectById(order.getGoodsId());
        if (g == null) {
            throw new ServiceException(ResultCode.FAILED_NOT_EXISTS);
        }
        OrderDetailVO vo = BeanUtil.copyProperties(order, OrderDetailVO.class);
        vo.setOrderId(order.getOrderId() == null ? null : String.valueOf(order.getOrderId()));
        vo.setGoodsId(order.getGoodsId() == null ? null : String.valueOf(order.getGoodsId()));
        vo.setBuyerId(order.getBuyerId() == null ? null : String.valueOf(order.getBuyerId()));
        vo.setSellerId(order.getSellerId() == null ? null : String.valueOf(order.getSellerId()));
        vo.setTitle(g.getTitle());
        vo.setConditionLevel(g.getConditionLevel());
        vo.setDetail(g.getDetail());
        GoodsCategory cat = goodsCategoryMapper.selectById(g.getCategoryId());
        vo.setCategoryName(cat == null ? null : cat.getName());
        List<GoodsImage> imgs = goodsImageMapper.selectList(
                Wrappers.<GoodsImage>lambdaQuery()
                        .eq(GoodsImage::getGoodsId, g.getGoodsId())
                        .orderByAsc(GoodsImage::getSort)
        );
        vo.setImages(imgs.stream().map(GoodsImage::getImagePath).collect(Collectors.toList()));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmReceipt(String authorizationHeader, long buyerId, Long orderId) {
        userCertificationClient.assertCertified(authorizationHeader);
        if (orderId == null) {
            throw new ServiceException(ResultCode.FAILED_PARAMS_VALIDATE);
        }

        TradeOrder order = orderMapper.selectOne(
                Wrappers.<TradeOrder>lambdaQuery()
                        .eq(TradeOrder::getOrderId, orderId)
                        .last(FOR_UPDATE)
        );
        if (order == null) {
            throw new ServiceException(ResultCode.FAILED_NOT_EXISTS);
        }
        if (!Objects.equals(order.getBuyerId(), buyerId)) {
            throw new ServiceException(ResultCode.FAILED_UNAUTHORIZED);
        }
        if (!Objects.equals(order.getStatus(), TradeOrder.STATUS_PENDING_CONFIRM)) {
            throw new ServiceException(ResultCode.FAILED_ORDER_STATUS_CONFLICT);
        }

        long sellerId = order.getSellerId();
        int price = order.getPrice() == null ? 0 : order.getPrice();
        if (price < 1) {
            throw new ServiceException(ResultCode.ERROR);
        }

        long first = Math.min(buyerId, sellerId);
        long second = Math.max(buyerId, sellerId);
        ensureIntegralAccount(first);
        ensureIntegralAccount(second);
        UserIntegral accFirst = lockIntegralAccount(first);
        UserIntegral accSecond = lockIntegralAccount(second);
        UserIntegral buyerAcc = first == buyerId ? accFirst : accSecond;
        UserIntegral sellerAcc = first == sellerId ? accFirst : accSecond;

        int buyerFrozen = nz(buyerAcc.getFrozenBalance());
        if (buyerFrozen < price) {
            throw new ServiceException(ResultCode.ERROR);
        }
        buyerAcc.setFrozenBalance(buyerFrozen - price);
        if (userIntegralMapper.updateById(buyerAcc) <= 0) {
            throw new ServiceException(ResultCode.ERROR);
        }

        int sellerBal = nz(sellerAcc.getBalance());
        sellerAcc.setBalance(sellerBal + price);
        if (userIntegralMapper.updateById(sellerAcc) <= 0) {
            throw new ServiceException(ResultCode.ERROR);
        }

        int buyerAvailAfter = nz(buyerAcc.getBalance());
        IntegralRecord buyerRec = new IntegralRecord();
        buyerRec.setUserId(buyerId);
        buyerRec.setType(IntegralRecordType.TRADE_OUT);
        buyerRec.setAmount(-price);
        buyerRec.setBalance(buyerAvailAfter);
        buyerRec.setRemark("确认收货，订单" + orderId);
        if (integralRecordMapper.insert(buyerRec) <= 0) {
            throw new ServiceException(ResultCode.ERROR);
        }

        IntegralRecord sellerRec = new IntegralRecord();
        sellerRec.setUserId(sellerId);
        sellerRec.setType(IntegralRecordType.TRADE_INCOME);
        sellerRec.setAmount(price);
        sellerRec.setBalance(sellerAcc.getBalance());
        sellerRec.setRemark("确认收货，订单" + orderId);
        if (integralRecordMapper.insert(sellerRec) <= 0) {
            throw new ServiceException(ResultCode.ERROR);
        }

        order.setStatus(TradeOrder.STATUS_COMPLETED);
        order.setConfirmTime(LocalDateTime.now());
        if (orderMapper.updateById(order) <= 0) {
            throw new ServiceException(ResultCode.ERROR);
        }
    }

    @Override
    public InnerOrderCreditCheckVO validateForCredit(Long orderId, Long raterId) {
        if (orderId == null || raterId == null) {
            throw new ServiceException(ResultCode.FAILED_PARAMS_VALIDATE);
        }
        TradeOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new ServiceException(ResultCode.FAILED_NOT_EXISTS);
        }
        if (!Objects.equals(order.getStatus(), TradeOrder.STATUS_COMPLETED)) {
            throw new ServiceException(ResultCode.FAILED_ORDER_STATUS_CONFLICT);
        }
        Long rateeId;
        if (Objects.equals(order.getBuyerId(), raterId)) {
            rateeId = order.getSellerId();
        } else if (Objects.equals(order.getSellerId(), raterId)) {
            rateeId = order.getBuyerId();
        } else {
            throw new ServiceException(ResultCode.FAILED_UNAUTHORIZED);
        }
        InnerOrderCreditCheckVO vo = new InnerOrderCreditCheckVO();
        vo.setOrderId(String.valueOf(order.getOrderId()));
        vo.setRaterId(String.valueOf(raterId));
        vo.setRateeId(String.valueOf(rateeId));
        vo.setStatus(order.getStatus());
        return vo;
    }

    private void freezeBuyerIntegral(long buyerId, int price) {
        ensureIntegralAccount(buyerId);
        UserIntegral buyer = lockIntegralAccount(buyerId);
        int bal = nz(buyer.getBalance());
        if (bal < price) {
            throw new ServiceException(ResultCode.FAILED_INTEGRAL_INSUFFICIENT);
        }
        buyer.setBalance(bal - price);
        buyer.setFrozenBalance(nz(buyer.getFrozenBalance()) + price);
        if (userIntegralMapper.updateById(buyer) <= 0) {
            throw new ServiceException(ResultCode.ERROR);
        }
    }

    private void ensureIntegralAccount(long userId) {
        UserIntegral exist = userIntegralMapper.selectOne(
                Wrappers.<UserIntegral>lambdaQuery().eq(UserIntegral::getUserId, userId)
        );
        if (exist != null) {
            return;
        }
        UserIntegral row = new UserIntegral();
        row.setUserId(userId);
        row.setBalance(0);
        row.setFrozenBalance(0);
        try {
            userIntegralMapper.insert(row);
        } catch (DuplicateKeyException ignored) {
            // 并发下他事务已插入
        }
    }

    private UserIntegral lockIntegralAccount(long userId) {
        UserIntegral acc = userIntegralMapper.selectOne(
                Wrappers.<UserIntegral>lambdaQuery()
                        .eq(UserIntegral::getUserId, userId)
                        .last(FOR_UPDATE)
        );
        if (acc == null) {
            throw new ServiceException(ResultCode.ERROR);
        }
        return acc;
    }

    private static int nz(Integer v) {
        return v == null ? 0 : v;
    }

    private Map<Long, String> loadGoodsTitleMap(List<Long> goodsIds) {
        if (goodsIds == null || goodsIds.isEmpty()) {
            return Map.of();
        }
        List<Goods> goods = goodsMapper.selectList(
                Wrappers.<Goods>lambdaQuery().in(Goods::getGoodsId, goodsIds)
        );
        Map<Long, String> map = new HashMap<>();
        for (Goods g : goods) {
            map.put(g.getGoodsId(), g.getTitle());
        }
        return map;
    }

    private Map<Long, String> loadCoverMap(List<Long> goodsIds) {
        if (goodsIds == null || goodsIds.isEmpty()) {
            return Map.of();
        }
        List<GoodsImage> imgs = goodsImageMapper.selectList(
                Wrappers.<GoodsImage>lambdaQuery()
                        .in(GoodsImage::getGoodsId, goodsIds)
                        .orderByAsc(GoodsImage::getGoodsId)
                        .orderByAsc(GoodsImage::getSort)
        );
        Map<Long, String> map = new HashMap<>();
        for (GoodsImage img : imgs) {
            map.putIfAbsent(img.getGoodsId(), img.getImagePath());
        }
        return map;
    }
}
