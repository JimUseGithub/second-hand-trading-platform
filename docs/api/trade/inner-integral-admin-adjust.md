# 内部 — 管理端积分手动调整

关联代码：[InnerIntegralController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/inner/InnerIntegralController.java)

## 请求

| 项目 | 内容 |
|------|------|
| 方法 | `POST` |
| 路径 | `/inner/integral/admin/adjust` |
| Header | `Authorization: Bearer {管理员 token}` |
| Body | `InnerIntegralManualAdjustDTO`：`userId`、`amount`（可负）、`remark`（≤100，写入流水） |

## 说明

- 仅调整**可用余额**；扣减后余额不可为负。
- 流水类型为 `tb_integral_record.type = 4`（手动调整）。

Feign：`com.zxj.api.trade.client.TradeIntegralFeignClient#manualAdjust`
