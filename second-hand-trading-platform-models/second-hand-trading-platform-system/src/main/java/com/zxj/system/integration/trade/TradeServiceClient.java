package com.zxj.system.integration.trade;

import com.zxj.api.trade.client.TradeGoodsCategoryFeignClient;
import com.zxj.api.trade.client.TradeGoodsInnerFeignClient;
import com.zxj.api.trade.dto.GoodsCategoryAddDTO;
import com.zxj.api.trade.dto.GoodsCategoryEditDTO;
import com.zxj.api.trade.dto.GoodsCategorySortDTO;
import com.zxj.api.trade.dto.InnerGoodsAddDTO;
import com.zxj.api.trade.dto.InnerGoodsEditDTO;
import com.zxj.api.trade.dto.InnerGoodsPageQueryDTO;
import com.zxj.api.trade.dto.InnerGoodsStatusDTO;
import com.zxj.api.trade.vo.GoodsCategoryVO;
import com.zxj.api.trade.vo.GoodsDetailVO;
import com.zxj.api.trade.vo.GoodsListItemVO;
import com.zxj.common.core.domain.R;
import com.zxj.common.core.domain.vo.PageVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 通过 OpenFeign + Nacos（服务名 trade-service）转发 trade 内部接口，不再使用固定 base-url。
 */
@Component
@RequiredArgsConstructor
public class TradeServiceClient {

    private final TradeGoodsCategoryFeignClient tradeGoodsCategoryFeignClient;
    private final TradeGoodsInnerFeignClient tradeGoodsInnerFeignClient;

    public R<List<GoodsCategoryVO>> categoryList(String authorizationHeader) {
        return tradeGoodsCategoryFeignClient.list(authorizationHeader);
    }

    public R<Void> categoryAdd(String authorizationHeader, GoodsCategoryAddDTO dto) {
        return tradeGoodsCategoryFeignClient.add(authorizationHeader, dto);
    }

    public R<Void> categoryEdit(String authorizationHeader, GoodsCategoryEditDTO dto) {
        return tradeGoodsCategoryFeignClient.edit(authorizationHeader, dto);
    }

    public R<Void> categoryDelete(String authorizationHeader, Long categoryId) {
        return tradeGoodsCategoryFeignClient.delete(authorizationHeader, categoryId);
    }

    public R<Void> categorySort(String authorizationHeader, GoodsCategorySortDTO dto) {
        return tradeGoodsCategoryFeignClient.sort(authorizationHeader, dto);
    }

    public R<PageVO<GoodsListItemVO>> goodsPage(String authorizationHeader, InnerGoodsPageQueryDTO q) {
        return tradeGoodsInnerFeignClient.page(authorizationHeader, q);
    }

    public R<GoodsDetailVO> goodsDetail(String authorizationHeader, Long goodsId) {
        return tradeGoodsInnerFeignClient.detail(authorizationHeader, goodsId);
    }

    public R<Void> goodsAdd(String authorizationHeader, InnerGoodsAddDTO dto) {
        return tradeGoodsInnerFeignClient.add(authorizationHeader, dto);
    }

    public R<Void> goodsEdit(String authorizationHeader, InnerGoodsEditDTO dto) {
        return tradeGoodsInnerFeignClient.edit(authorizationHeader, dto);
    }

    public R<Void> goodsDelete(String authorizationHeader, Long goodsId) {
        return tradeGoodsInnerFeignClient.delete(authorizationHeader, goodsId);
    }

    public R<Void> goodsStatus(String authorizationHeader, InnerGoodsStatusDTO dto) {
        return tradeGoodsInnerFeignClient.status(authorizationHeader, dto);
    }
}
