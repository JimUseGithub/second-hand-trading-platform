# 内部接口 — 交易域统计概览

供 **system-service** 调用。需管理员身份（与 `/inner/goods/**` 一致）。

关联代码：[InnerStatsController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/inner/InnerStatsController.java)

## 请求

| 项目 | 内容 |
|------|------|
| 方法 | `GET` |
| 路径 | `/inner/stats/overview` |
| Header | `Authorization: Bearer {管理员 token}` |

## 响应 `data`

| 字段 | 类型 | 说明 |
|------|------|------|
| goodsTotal | string | 商品总数 |
| orderTotal | string | 订单总数 |
| integralRecordTotal | string | 积分流水总条数 |
| integralRecordTodayCount | string | 当日新增流水条数 |
| integralNetAmountToday | string | 当日流水 amount 净值 |

Feign：`com.zxj.api.trade.client.TradeStatsFeignClient`
