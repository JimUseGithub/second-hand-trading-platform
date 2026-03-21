package com.zxj.system.integration.trade;

import cn.hutool.core.util.StrUtil;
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
import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import com.zxj.common.core.domain.vo.PageVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

/**
 * 通过 OpenFeign + Nacos 调用 trade-service。
 * <p>
 * {@code Authorization} 优先使用 Controller 显式传入的值；若为空则从当前线程的 HTTP 请求再取一次，
 * 避免部分场景下方法参数未绑定到 Header 时 Feign 未带上 token，导致 trade 侧拦截器无法写入上下文。
 * </p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TradeServiceClient {

    private final TradeGoodsCategoryFeignClient tradeGoodsCategoryFeignClient;
    private final TradeGoodsInnerFeignClient tradeGoodsInnerFeignClient;

    /**
     * 解析要发往 trade 的 Authorization 头：非空优先用显式参数，否则从当前 Servlet 请求读取。
     */
    private String resolveAuthorization(String authorizationHeader) {
        if (StrUtil.isNotBlank(authorizationHeader)) {
            return authorizationHeader;
        }
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return null;
        }
        String fromRequest = attrs.getRequest().getHeader(HttpConstants.AUTHENTICATION);
        if (StrUtil.isNotBlank(fromRequest)) {
            if (log.isDebugEnabled()) {
                log.debug("TradeServiceClient: 使用当前请求中的 Authorization 转发 Feign（方法参数为空）");
            }
            return fromRequest;
        }
        return null;
    }

    public R<List<GoodsCategoryVO>> categoryList(String authorizationHeader) {
        return tradeGoodsCategoryFeignClient.list(resolveAuthorization(authorizationHeader));
    }

    public R<Void> categoryAdd(String authorizationHeader, GoodsCategoryAddDTO dto) {
        return tradeGoodsCategoryFeignClient.add(resolveAuthorization(authorizationHeader), dto);
    }

    public R<Void> categoryEdit(String authorizationHeader, GoodsCategoryEditDTO dto) {
        return tradeGoodsCategoryFeignClient.edit(resolveAuthorization(authorizationHeader), dto);
    }

    public R<Void> categoryDelete(String authorizationHeader, Long categoryId) {
        return tradeGoodsCategoryFeignClient.delete(resolveAuthorization(authorizationHeader), categoryId);
    }

    public R<Void> categorySort(String authorizationHeader, GoodsCategorySortDTO dto) {
        return tradeGoodsCategoryFeignClient.sort(resolveAuthorization(authorizationHeader), dto);
    }

    public R<PageVO<GoodsListItemVO>> goodsPage(String authorizationHeader, InnerGoodsPageQueryDTO q) {
        return tradeGoodsInnerFeignClient.page(resolveAuthorization(authorizationHeader), q);
    }

    public R<GoodsDetailVO> goodsDetail(String authorizationHeader, Long goodsId) {
        return tradeGoodsInnerFeignClient.detail(resolveAuthorization(authorizationHeader), goodsId);
    }

    public R<Void> goodsAdd(String authorizationHeader, InnerGoodsAddDTO dto) {
        return tradeGoodsInnerFeignClient.add(resolveAuthorization(authorizationHeader), dto);
    }

    public R<Void> goodsEdit(String authorizationHeader, InnerGoodsEditDTO dto) {
        return tradeGoodsInnerFeignClient.edit(resolveAuthorization(authorizationHeader), dto);
    }

    public R<Void> goodsDelete(String authorizationHeader, Long goodsId) {
        return tradeGoodsInnerFeignClient.delete(resolveAuthorization(authorizationHeader), goodsId);
    }

    public R<Void> goodsStatus(String authorizationHeader, InnerGoodsStatusDTO dto) {
        return tradeGoodsInnerFeignClient.status(resolveAuthorization(authorizationHeader), dto);
    }
}
