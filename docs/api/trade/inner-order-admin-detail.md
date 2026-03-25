# 内部 — 管理端订单详情

关联代码：[InnerOrderController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/inner/InnerOrderController.java)

## 请求

| 项目 | 内容 |
|------|------|
| 方法 | `GET` |
| 路径 | `/inner/order/admin/detail/{orderId}` |
| Header | `Authorization: Bearer {管理员 token}` |

## 响应

`R<OrderDetailVO>`

Feign：`com.zxj.api.trade.client.TradeOrderAdminFeignClient#adminDetail`
