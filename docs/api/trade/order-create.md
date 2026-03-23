# 积分下单（C 端）

关联代码：[OrderController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/order/OrderController.java)  
DTO：[OrderCreateDTO.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/domain/order/dto/OrderCreateDTO.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `POST` |
| 网关完整 URL | `POST /api/friend/trade/order/create` |
| Content-Type | `application/json` |
| 鉴权 | 是，普通用户 JWT |
| 事务 | 同一事务内：**创建订单** + **买家冻结积分**（可用转冻结）+ **商品状态→已下单** |

## 2. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 |
|--------|------|------|------|------|
| Authorization | Header | string | 是 | `Bearer {用户token}` |

### JSON Body

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| goodsId | number | 是 | 须为「上架」且未被下单；不能买自己的商品 |

## 3. 响应结构

`R<string>`，`data` 为新建 `orderId`（JSON 字符串）。

## 4. 常见业务码

| code | 说明 |
|------|------|
| 3202 | 商品非上架或已下单 |
| 3203 | 积分不足 |
| 3205 | 不能购买自己的商品 |
| 3107 | 未实名或未通过审核（经 user-service 校验） |
