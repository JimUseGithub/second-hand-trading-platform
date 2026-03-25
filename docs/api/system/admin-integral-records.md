# 管理端 — 积分流水查询（按用户ID筛选）

关联代码：[AdminIntegralController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminIntegralController.java)

## 请求

| 项目 | 内容 |
|------|------|
| 网关 | `GET /api/system/integral/records?userId=...&pageNo=...&pageSize=...` |
| 直连 system | `GET /integral/records?userId=...&pageNo=...&pageSize=...` |
| 鉴权 | 管理员 JWT |
| Query | `userId`（必填），`pageNo`、`pageSize`（分页参数） |

## 响应

`R<PageVO<IntegralRecordItemVO>>`（字段参考 C 端积分中心接口）。本接口由 system 转发至 trade：`GET /inner/integral/admin/records`。

