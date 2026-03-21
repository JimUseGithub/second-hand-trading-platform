package com.zxj.api.trade.client;

import com.zxj.api.trade.dto.InnerGoodsAddDTO;
import com.zxj.api.trade.dto.InnerGoodsEditDTO;
import com.zxj.api.trade.dto.InnerGoodsPageQueryDTO;
import com.zxj.api.trade.dto.InnerGoodsStatusDTO;
import com.zxj.api.trade.vo.GoodsDetailVO;
import com.zxj.api.trade.vo.GoodsListItemVO;
import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import com.zxj.common.core.domain.vo.PageVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "trade-service", contextId = "tradeGoodsInnerFeignClient", path = "/inner/goods")
public interface TradeGoodsInnerFeignClient {

    @GetMapping("/page")
    R<PageVO<GoodsListItemVO>> page(@RequestHeader(HttpConstants.AUTHENTICATION) String authorization,
                                    @SpringQueryMap InnerGoodsPageQueryDTO query);

    @GetMapping("/detail/{goodsId}")
    R<GoodsDetailVO> detail(@RequestHeader(HttpConstants.AUTHENTICATION) String authorization,
                            @PathVariable("goodsId") Long goodsId);

    @PostMapping("/add")
    R<Void> add(@RequestHeader(HttpConstants.AUTHENTICATION) String authorization,
                @RequestBody InnerGoodsAddDTO dto);

    @PutMapping("/edit")
    R<Void> edit(@RequestHeader(HttpConstants.AUTHENTICATION) String authorization,
                 @RequestBody InnerGoodsEditDTO dto);

    @DeleteMapping("/delete")
    R<Void> delete(@RequestHeader(HttpConstants.AUTHENTICATION) String authorization,
                   @RequestParam("goodsId") Long goodsId);

    @PutMapping("/status")
    R<Void> status(@RequestHeader(HttpConstants.AUTHENTICATION) String authorization,
                   @RequestBody InnerGoodsStatusDTO dto);
}
