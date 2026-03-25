# 管理端 — 订单分页

关联代码：[AdminOrderController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminOrderController.java)

## 请求

| 项目 | 内容 |
|------|------|
| 网关 | `GET /api/system/order/page` |
| 直连 system | `GET /order/page` |
| 鉴权 | 管理员 JWT |
| Query | `pageNo`、`pageSize`、可选订单 `status`（0/1） |

## 响应

`R<PageVO<OrderListItemVO>>`（转发 trade `/inner/order/admin/page`）。
