# 提交订单评价

关联代码：[CreditController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/credit/CreditController.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `POST` |
| 网关完整 URL | `/api/friend/user/credit/submit` |
| 下游路径 | `/credit/submit` |
| Content-Type | `application/json` |
| 鉴权 | 普通用户 JWT |

## 2. 请求参数

### Header

| 参数名 | 位置 | 类型 | 必填 | 说明 |
|--------|------|------|------|------|
| Authorization | Header | string | 是 | `Bearer {用户token}` |

### JSON Body

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| orderId | number | 是 | 订单 id |
| type | number | 是 | 评价类型：`1` 好评（+5），`2` 差评（-10） |

## 3. 业务规则

- 调用 trade 内部接口校验：订单必须已完成、评价人必须是买家或卖家；
- 同一订单同一评价人仅允许一次（唯一索引 `uk_order_rater(order_id, rater_id)`）；
- 成功后写入 `tb_credit_record`，并更新被评价人的 `tb_user.credit_score`（同一事务）。

## 4. 常见业务码

| code | 说明 |
|------|------|
| 3301 | 您已经评价过该订单 |
| 3204 | 当前订单状态不允许该操作 |
| 3001 | 无评价权限 |
