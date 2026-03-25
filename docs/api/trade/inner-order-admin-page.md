# 内部 — 管理端订单分页（全量）

关联代码：[InnerOrderController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/inner/InnerOrderController.java)

## 请求

| 项目 | 内容 |
|------|------|
| 方法 | `GET` |
| 路径 | `/inner/order/admin/page` |
| Header | `Authorization: Bearer {管理员 token}` |
| Query | 与 `InnerOrderPageQueryDTO` 一致：`pageNo`、`pageSize`、可选 `status` |

## 响应

`R<PageVO<OrderListItemVO>>`（与同 C 端列表项结构一致）。

Feign：`com.zxj.api.trade.client.TradeOrderAdminFeignClient#adminPage`
