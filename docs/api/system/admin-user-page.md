# 管理端 — 用户分页

关联代码：[AdminUserController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminUserController.java)

## 请求

| 项目 | 内容 |
|------|------|
| 网关 | `GET /api/system/user/page` |
| 直连 system | `GET /user/page` |
| Query | `UserAdminQueryDTO`（`pageNum`、`pageSize` 等） |

转发：`GET /inner/user/page`（无审计）。
