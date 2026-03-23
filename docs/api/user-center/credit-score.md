# 我的信用分

关联代码：[CreditController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/credit/CreditController.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `GET` |
| 网关完整 URL | `/api/friend/user/credit/score` |
| 下游路径 | `/credit/score` |
| 鉴权 | 普通用户 JWT |

## 2. 响应结构

`R<CreditScoreVO>`

| 字段 | 类型 | 说明 |
|------|------|------|
| userId | string | 当前用户 id |
| creditScore | number | 当前信用分 |
