# 订单详情（C 端）

关联代码：[OrderController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/order/OrderController.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `GET` |
| 网关完整 URL | `GET /api/friend/trade/order/detail/{orderId}` |
| 下游路径 | `GET /order/detail/{orderId}` |
| 鉴权 | 是；仅 **买家或卖家** 本人可查 |

## 2. 响应结构

`R<OrderDetailVO>`：订单字段 + 商品标题、分类、成色、详情、图片列表等。
