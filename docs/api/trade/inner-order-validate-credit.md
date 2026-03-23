# 内部 — 订单评价前校验（供 user-service）

关联代码：[InnerOrderController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/inner/InnerOrderController.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `GET` |
| 下游路径 | `/inner/order/validate-credit` |
| 鉴权 | 内部接口（通常不经网关） |

## 2. 请求参数（Query）

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderId | string | 是 | 订单 id |
| raterId | string | 是 | 评价人用户 id |

## 3. 业务规则

- 订单必须存在；
- 订单状态必须是 **已完成**（`status=1`）；
- `raterId` 必须是订单买家或卖家；
- 通过时返回被评价人 `rateeId`。

## 4. 响应结构

`R<InnerOrderCreditCheckVO>`

| 字段 | 说明 |
|------|------|
| orderId | 订单 id（JSON 字符串） |
| raterId | 评价人 id（JSON 字符串） |
| rateeId | 被评价人 id（JSON 字符串） |
| status | 订单状态（当前应为 1） |
