package com.zxj.api.trade.client;

import com.zxj.api.trade.dto.InnerIntegralBatchBalanceDTO;
import com.zxj.api.trade.dto.InnerIntegralManualAdjustDTO;
import com.zxj.api.trade.dto.InnerIntegralRecordsPageQueryDTO;
import com.zxj.api.trade.vo.IntegralBalanceVO;
import com.zxj.api.trade.vo.IntegralRecordItemVO;
import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import com.zxj.common.core.domain.vo.PageVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * trade-service 积分内部接口（如 user-center 实名通过后赠送积分）。
 * <p>服务发现：{@code spring.application.name = trade-service}
 */
@FeignClient(name = "trade-service", contextId = "tradeIntegralFeignClient", path = "/inner/integral")
public interface TradeIntegralFeignClient {

    @PostMapping("/certification/reward")
    R<Void> grantCertificationReward(@RequestParam("userId") Long userId);

    @PostMapping("/admin/adjust")
    R<Void> manualAdjust(@RequestHeader(HttpConstants.AUTHENTICATION) String authorization,
                         @RequestBody InnerIntegralManualAdjustDTO dto);

    @PostMapping("/admin/balance/batch")
    R<Map<String, IntegralBalanceVO>> batchBalance(@RequestHeader(HttpConstants.AUTHENTICATION) String authorization,
                                                   @RequestBody InnerIntegralBatchBalanceDTO dto);

    @GetMapping("/admin/records")
    R<PageVO<IntegralRecordItemVO>> adminRecords(@RequestHeader(HttpConstants.AUTHENTICATION) String authorization,
                                                 @SpringQueryMap InnerIntegralRecordsPageQueryDTO query);
}
