package com.zxj.api.trade.client;

import com.zxj.api.trade.dto.GoodsCategoryAddDTO;
import com.zxj.api.trade.dto.GoodsCategoryEditDTO;
import com.zxj.api.trade.dto.GoodsCategorySortDTO;
import com.zxj.api.trade.vo.GoodsCategoryVO;
import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "trade-service", contextId = "tradeGoodsCategoryFeignClient", path = "/inner/goods-category")
public interface TradeGoodsCategoryFeignClient {

    @GetMapping("/list")
    R<List<GoodsCategoryVO>> list(@RequestHeader(HttpConstants.AUTHENTICATION) String authorization);

    @PostMapping("/add")
    R<Void> add(@RequestHeader(HttpConstants.AUTHENTICATION) String authorization,
                @RequestBody GoodsCategoryAddDTO dto);

    @PutMapping("/edit")
    R<Void> edit(@RequestHeader(HttpConstants.AUTHENTICATION) String authorization,
                 @RequestBody GoodsCategoryEditDTO dto);

    @DeleteMapping("/delete")
    R<Void> delete(@RequestHeader(HttpConstants.AUTHENTICATION) String authorization,
                    @RequestParam("categoryId") Long categoryId);

    @PostMapping("/sort")
    R<Void> sort(@RequestHeader(HttpConstants.AUTHENTICATION) String authorization,
                 @RequestBody GoodsCategorySortDTO dto);
}
