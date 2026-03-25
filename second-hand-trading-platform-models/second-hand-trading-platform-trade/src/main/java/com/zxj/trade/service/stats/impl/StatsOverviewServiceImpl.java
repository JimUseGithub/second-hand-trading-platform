package com.zxj.trade.service.stats.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.zxj.api.trade.vo.TradeStatsOverviewVO;
import com.zxj.trade.domain.integral.entity.IntegralRecord;
import com.zxj.trade.mapper.goods.GoodsMapper;
import com.zxj.trade.mapper.integral.IntegralRecordMapper;
import com.zxj.trade.mapper.order.OrderMapper;
import com.zxj.trade.service.stats.IStatsOverviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatsOverviewServiceImpl implements IStatsOverviewService {

    private final GoodsMapper goodsMapper;
    private final OrderMapper orderMapper;
    private final IntegralRecordMapper integralRecordMapper;

    @Override
    public TradeStatsOverviewVO overview() {
        LocalDateTime dayStart = LocalDate.now().atStartOfDay();

        long goodsTotal = goodsMapper.selectCount(null);
        long orderTotal = orderMapper.selectCount(null);
        long integralTotal = integralRecordMapper.selectCount(null);

        long integralTodayCount = integralRecordMapper.selectCount(
                new QueryWrapper<IntegralRecord>().ge("create_time", dayStart)
        );

        long netToday = sumAmountSince(dayStart);

        TradeStatsOverviewVO vo = new TradeStatsOverviewVO();
        vo.setGoodsTotal(String.valueOf(goodsTotal));
        vo.setOrderTotal(String.valueOf(orderTotal));
        vo.setIntegralRecordTotal(String.valueOf(integralTotal));
        vo.setIntegralRecordTodayCount(String.valueOf(integralTodayCount));
        vo.setIntegralNetAmountToday(String.valueOf(netToday));
        return vo;
    }

    private long sumAmountSince(LocalDateTime startInclusive) {
        QueryWrapper<IntegralRecord> w = new QueryWrapper<>();
        w.select("IFNULL(SUM(amount),0) AS net_amt");
        w.ge("create_time", startInclusive);
        List<Map<String, Object>> maps = integralRecordMapper.selectMaps(w);
        if (maps == null || maps.isEmpty()) {
            return 0L;
        }
        Object raw = firstValue(maps.get(0));
        return toLong(raw);
    }

    private static Object firstValue(Map<String, Object> row) {
        if (row == null || row.isEmpty()) {
            return null;
        }
        Collection<Object> values = row.values();
        return values.iterator().next();
    }

    private static long toLong(Object v) {
        if (v == null) {
            return 0L;
        }
        if (v instanceof Number n) {
            return n.longValue();
        }
        try {
            return Long.parseLong(v.toString());
        } catch (NumberFormatException e) {
            return 0L;
        }
    }
}
