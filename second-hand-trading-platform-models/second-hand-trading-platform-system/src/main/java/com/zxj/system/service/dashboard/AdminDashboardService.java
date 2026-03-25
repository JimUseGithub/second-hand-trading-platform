package com.zxj.system.service.dashboard;

import com.zxj.api.trade.vo.TradeStatsOverviewVO;
import com.zxj.api.user.vo.UserStatsOverviewVO;
import com.zxj.common.core.domain.R;
import com.zxj.common.core.enums.ResultCode;
import com.zxj.common.security.exception.ServiceException;
import com.zxj.system.domain.admin.vo.AdminDashboardOverviewVO;
import com.zxj.system.integration.trade.TradeStatsClient;
import com.zxj.system.integration.user.UserCenterServiceClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminDashboardService {

    private final UserCenterServiceClient userCenterServiceClient;
    private final TradeStatsClient tradeStatsClient;

    public AdminDashboardOverviewVO overview(String authorizationHeader) {
        R<UserStatsOverviewVO> u = userCenterServiceClient.statsOverview(authorizationHeader);
        if (u == null || u.getCode() != ResultCode.SUCCESS.getCode() || u.getData() == null) {
            throw new ServiceException(ResultCode.ERROR);
        }
        R<TradeStatsOverviewVO> t = tradeStatsClient.overview(authorizationHeader);
        if (t == null || t.getCode() != ResultCode.SUCCESS.getCode() || t.getData() == null) {
            throw new ServiceException(ResultCode.ERROR);
        }

        UserStatsOverviewVO uv = u.getData();
        TradeStatsOverviewVO tv = t.getData();

        AdminDashboardOverviewVO vo = new AdminDashboardOverviewVO();
        vo.setUserTotal(uv.getUserTotal());
        vo.setGoodsTotal(tv.getGoodsTotal());
        vo.setOrderTotal(tv.getOrderTotal());
        vo.setIntegralRecordTotal(tv.getIntegralRecordTotal());
        vo.setIntegralRecordTodayCount(tv.getIntegralRecordTodayCount());
        vo.setIntegralNetAmountToday(tv.getIntegralNetAmountToday());
        return vo;
    }
}
