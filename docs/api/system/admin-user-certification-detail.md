# 管理端 — 实名认证详情

关联代码：[AdminUserController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminUserController.java)

## 请求

| 网关 | `GET /api/system/user/certification/`（路径含 `{userId}`） |
| 直连 system | `GET /user/certification/{userId}` |

转发：`GET /inner/user/certification/{userId}`（无审计）。
