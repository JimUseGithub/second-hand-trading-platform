# 积分余额（C 端）

关联代码：[IntegralController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/integral/IntegralController.java)  
VO：[IntegralBalanceVO.java](../../../second-hand-trading-platform-api/src/main/java/com/zxj/api/trade/vo/IntegralBalanceVO.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `GET` |
| 网关完整 URL | `GET /api/friend/trade/integral/balance` |
| 下游路径 | `GET /integral/balance` |
| 鉴权 | 是，普通用户 JWT |

## 2. 响应结构

`R<IntegralBalanceVO>`：

| 字段 | 说明 |
|------|------|
| balance | 可用积分 |
| frozenBalance | 冻结积分（下单未确认收货等） |

无积分账户时返回 `balance=0`、`frozenBalance=0`。
