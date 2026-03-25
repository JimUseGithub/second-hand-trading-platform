package com.zxj.system.integration.trade;

import cn.hutool.core.util.StrUtil;
import com.zxj.api.trade.client.TradeStatsFeignClient;
import com.zxj.api.trade.vo.TradeStatsOverviewVO;
import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
@RequiredArgsConstructor
public class TradeStatsClient {

    private final TradeStatsFeignClient tradeStatsFeignClient;

    private String resolveAuthorization(String authorizationHeader) {
        if (StrUtil.isNotBlank(authorizationHeader)) {
            return authorizationHeader;
        }
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return null;
        }
        return attrs.getRequest().getHeader(HttpConstants.AUTHENTICATION);
    }

    public R<TradeStatsOverviewVO> overview(String authorizationHeader) {
        return tradeStatsFeignClient.overview(resolveAuthorization(authorizationHeader));
    }
}
