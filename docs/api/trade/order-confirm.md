# 确认收货（C 端）

关联代码：[OrderController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/order/OrderController.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `PUT` |
| 网关完整 URL | `PUT /api/friend/trade/order/confirm/{orderId}` |
| 下游路径 | `PUT /order/confirm/{orderId}` |
| 鉴权 | 是，**仅买家**；会再次调用实名认证校验 |
| 事务 | 同一事务：**买家解冻已冻结积分（成交划出）** + **卖家可用积分入账** + **双方积分流水**（类型 3 支出 / 类型 2 收入）+ **订单状态→已完成** + `confirm_time` |

## 2. 常见业务码

| code | 说明 |
|------|------|
| 3204 | 订单非待确认收货 |
| 3001 | 非买家本人 |
