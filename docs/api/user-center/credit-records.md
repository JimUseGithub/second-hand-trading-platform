# 我的信用评价记录

关联代码：[CreditController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/credit/CreditController.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `GET` |
| 网关完整 URL | `/api/friend/user/credit/records` |
| 下游路径 | `/credit/records` |
| 鉴权 | 普通用户 JWT |

## 2. 业务说明

- 读取当前用户作为 `ratee_id` 的被评价记录；
- 按 `create_time` 倒序；
- 最多返回 100 条。

## 3. 响应结构

`R<List<CreditRecordVO>>`

| 字段 | 类型 | 说明 |
|------|------|------|
| id | string | 记录 id |
| orderId | string | 订单 id |
| raterId | string | 评价人 id |
| type | number | 1 好评 / 2 差评 |
| scoreDelta | number | 分数变动（+5/-10） |
| createTime | string | 评价时间 |
