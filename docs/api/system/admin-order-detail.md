# 管理端 — 订单详情

关联代码：[AdminOrderController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminOrderController.java)

## 请求

| 项目 | 内容 |
|------|------|
| 网关 | `GET /api/system/order/detail/{orderId}` |
| 直连 system | `GET /order/detail/{orderId}` |
| 鉴权 | 管理员 JWT |

## 响应

`R<OrderDetailVO>`（转发 trade `/inner/order/admin/detail/{orderId}`）。
