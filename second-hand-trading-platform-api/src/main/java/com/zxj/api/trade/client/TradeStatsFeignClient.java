package com.zxj.api.trade.client;

import com.zxj.api.trade.vo.TradeStatsOverviewVO;
import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * trade-service：管理端数据统计（内部接口）。
 */
@FeignClient(name = "trade-service", contextId = "tradeStatsFeignClient", path = "/inner/stats")
public interface TradeStatsFeignClient {

    @GetMapping("/overview")
    R<TradeStatsOverviewVO> overview(@RequestHeader(HttpConstants.AUTHENTICATION) String authorization);
}
