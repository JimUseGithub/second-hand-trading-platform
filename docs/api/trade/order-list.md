# 订单列表（C 端）

关联代码：[OrderController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/order/OrderController.java)  
Query：[OrderListQueryDTO.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/domain/order/dto/OrderListQueryDTO.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `GET` |
| 网关完整 URL | `GET /api/friend/trade/order/list` |
| 鉴权 | 是，普通用户 JWT |

## 2. 请求参数（Query）

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| side | string | 是 | `buyer`=我买的，`seller`=我卖的 |
| status | number | 否 | `0` 待确认收货，`1` 已完成；不传为全部 |
| pageNo | number | 否 | 默认 1 |
| pageSize | number | 否 | 默认 20 |

## 3. 响应结构

`R<PageVO<OrderListItemVO>>`：含 `orderId`、`goodsId`、`goodsTitle`、`coverImage`、`price`、`status`、`buyerId`、`sellerId`、`createTime`、`confirmTime` 等。
