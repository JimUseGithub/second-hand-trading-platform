# 内部 — 管理端批量查询积分余额

关联代码：[InnerIntegralController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/inner/InnerIntegralController.java)

## 请求

| 项目 | 内容 |
|------|------|
| 方法 | `POST` |
| 路径 | `/inner/integral/admin/balance/batch` |
| Header | `Authorization: Bearer {管理员 token}` |
| Body | `InnerIntegralBatchBalanceDTO`：`userIds` |

## 响应

`R<Map<string, IntegralBalanceVO>>`，key 为 `userId`（string），value 为余额结构（`balance`/`frozenBalance`）。

Feign：`com.zxj.api.trade.client.TradeIntegralFeignClient#batchBalance`

