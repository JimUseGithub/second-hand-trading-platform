# 管理端 — 用户积分列表

关联代码：[AdminIntegralController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminIntegralController.java)

## 请求

| 项目 | 内容 |
|------|------|
| 网关 | `GET /api/system/integral/user/list` |
| 直连 system | `GET /integral/user/list` |
| 鉴权 | 管理员 JWT |
| Query | 复用 `UserAdminQueryDTO`：`pageNum`、`pageSize`、可选 `studentId/name/status` |

## 响应

`R<PageVO<AdminIntegralUserItemVO>>`：

- `userId`：字符串
- `name`：用户名
- `balance`：可用积分余额

实现说明：system 聚合 `user-service /inner/user/page`（用户名） + `trade-service /inner/integral/admin/balance/batch`（余额）。

