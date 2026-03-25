# 内部 — 管理端积分流水查询（按用户ID筛选）

关联代码：[InnerIntegralController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/inner/InnerIntegralController.java)

## 请求

| 项目 | 内容 |
|------|------|
| 方法 | `GET` |
| 路径 | `/inner/integral/admin/records` |
| Header | `Authorization: Bearer {管理员 token}` |
| Query | `userId`（必填），`pageNo`、`pageSize`（分页参数，沿用 `PageQuery`） |

## 响应

`R<PageVO<IntegralRecordItemVO>>`，字段与 C 端积分中心接口一致（`id/type/amount/balance/remark/createTime`）。

Feign：`com.zxj.api.trade.client.TradeIntegralFeignClient#adminRecords`

