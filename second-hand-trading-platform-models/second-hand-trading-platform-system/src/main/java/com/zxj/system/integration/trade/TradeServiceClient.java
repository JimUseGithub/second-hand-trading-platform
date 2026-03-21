package com.zxj.system.integration.trade;

import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import com.zxj.common.core.domain.vo.PageVO;
import com.zxj.common.core.enums.ResultCode;
import com.zxj.common.security.exception.ServiceException;
import com.zxj.system.integration.trade.dto.TradeGoodsCategoryAddDTO;
import com.zxj.system.integration.trade.dto.TradeGoodsCategoryEditDTO;
import com.zxj.system.integration.trade.dto.TradeGoodsCategorySortDTO;
import com.zxj.system.integration.trade.dto.TradeInnerGoodsAddDTO;
import com.zxj.system.integration.trade.dto.TradeInnerGoodsEditDTO;
import com.zxj.system.integration.trade.dto.TradeInnerGoodsPageQueryDTO;
import com.zxj.system.integration.trade.dto.TradeInnerGoodsStatusDTO;
import com.zxj.system.integration.trade.vo.TradeGoodsCategoryVO;
import com.zxj.system.integration.trade.vo.TradeGoodsDetailVO;
import com.zxj.system.integration.trade.vo.TradeGoodsListItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@Component
@RequiredArgsConstructor
public class TradeServiceClient {

    private final RestTemplate restTemplate;

    @Value("${zxj.trade.service.base-url:http://127.0.0.1:9203}")
    private String tradeServiceBaseUrl;

    private HttpHeaders authHeaders(String authorizationHeader) {
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpConstants.AUTHENTICATION, authorizationHeader);
        return headers;
    }

    public R<List<TradeGoodsCategoryVO>> categoryList(String authorizationHeader) {
        String url = tradeServiceBaseUrl + "/inner/goods-category/list";
        return exchange(url, HttpMethod.GET, new HttpEntity<>(authHeaders(authorizationHeader)),
                new ParameterizedTypeReference<>() {
                });
    }

    public R<Void> categoryAdd(String authorizationHeader, TradeGoodsCategoryAddDTO dto) {
        String url = tradeServiceBaseUrl + "/inner/goods-category/add";
        return exchange(url, HttpMethod.POST, new HttpEntity<>(dto, authHeaders(authorizationHeader)),
                new ParameterizedTypeReference<>() {
                });
    }

    public R<Void> categoryEdit(String authorizationHeader, TradeGoodsCategoryEditDTO dto) {
        String url = tradeServiceBaseUrl + "/inner/goods-category/edit";
        return exchange(url, HttpMethod.PUT, new HttpEntity<>(dto, authHeaders(authorizationHeader)),
                new ParameterizedTypeReference<>() {
                });
    }

    public R<Void> categoryDelete(String authorizationHeader, Long categoryId) {
        String url = UriComponentsBuilder.fromHttpUrl(tradeServiceBaseUrl + "/inner/goods-category/delete")
                .queryParam("categoryId", categoryId)
                .toUriString();
        return exchange(url, HttpMethod.DELETE, new HttpEntity<>(authHeaders(authorizationHeader)),
                new ParameterizedTypeReference<>() {
                });
    }

    public R<Void> categorySort(String authorizationHeader, TradeGoodsCategorySortDTO dto) {
        String url = tradeServiceBaseUrl + "/inner/goods-category/sort";
        return exchange(url, HttpMethod.POST, new HttpEntity<>(dto, authHeaders(authorizationHeader)),
                new ParameterizedTypeReference<>() {
                });
    }

    public R<PageVO<TradeGoodsListItemVO>> goodsPage(String authorizationHeader, TradeInnerGoodsPageQueryDTO q) {
        UriComponentsBuilder b = UriComponentsBuilder.fromHttpUrl(tradeServiceBaseUrl + "/inner/goods/page");
        b.queryParam("pageNo", q.getPageNo());
        b.queryParam("pageSize", q.getPageSize());
        if (q.getCategoryId() != null) {
            b.queryParam("categoryId", q.getCategoryId());
        }
        if (q.getKeyword() != null) {
            b.queryParam("keyword", q.getKeyword());
        }
        if (q.getStatus() != null) {
            b.queryParam("status", q.getStatus());
        }
        if (q.getSource() != null) {
            b.queryParam("source", q.getSource());
        }
        if (q.getSellerId() != null) {
            b.queryParam("sellerId", q.getSellerId());
        }
        return exchange(b.toUriString(), HttpMethod.GET, new HttpEntity<>(authHeaders(authorizationHeader)),
                new ParameterizedTypeReference<>() {
                });
    }

    public R<TradeGoodsDetailVO> goodsDetail(String authorizationHeader, Long goodsId) {
        String url = tradeServiceBaseUrl + "/inner/goods/detail/" + goodsId;
        return exchange(url, HttpMethod.GET, new HttpEntity<>(authHeaders(authorizationHeader)),
                new ParameterizedTypeReference<>() {
                });
    }

    public R<Void> goodsAdd(String authorizationHeader, TradeInnerGoodsAddDTO dto) {
        String url = tradeServiceBaseUrl + "/inner/goods/add";
        return exchange(url, HttpMethod.POST, new HttpEntity<>(dto, authHeaders(authorizationHeader)),
                new ParameterizedTypeReference<>() {
                });
    }

    public R<Void> goodsEdit(String authorizationHeader, TradeInnerGoodsEditDTO dto) {
        String url = tradeServiceBaseUrl + "/inner/goods/edit";
        return exchange(url, HttpMethod.PUT, new HttpEntity<>(dto, authHeaders(authorizationHeader)),
                new ParameterizedTypeReference<>() {
                });
    }

    public R<Void> goodsDelete(String authorizationHeader, Long goodsId) {
        String url = UriComponentsBuilder.fromHttpUrl(tradeServiceBaseUrl + "/inner/goods/delete")
                .queryParam("goodsId", goodsId)
                .toUriString();
        return exchange(url, HttpMethod.DELETE, new HttpEntity<>(authHeaders(authorizationHeader)),
                new ParameterizedTypeReference<>() {
                });
    }

    public R<Void> goodsStatus(String authorizationHeader, TradeInnerGoodsStatusDTO dto) {
        String url = tradeServiceBaseUrl + "/inner/goods/status";
        return exchange(url, HttpMethod.PUT, new HttpEntity<>(dto, authHeaders(authorizationHeader)),
                new ParameterizedTypeReference<>() {
                });
    }

    private <T> R<T> exchange(String url, HttpMethod method, HttpEntity<?> entity,
                              ParameterizedTypeReference<R<T>> typeRef) {
        try {
            ResponseEntity<R<T>> resp = restTemplate.exchange(url, method, entity, typeRef);
            R<T> body = resp.getBody();
            if (body == null) {
                throw new ServiceException(ResultCode.ERROR);
            }
            return body;
        } catch (RestClientException e) {
            throw new ServiceException(ResultCode.ERROR);
        }
    }
}
