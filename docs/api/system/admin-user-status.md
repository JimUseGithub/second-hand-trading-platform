# 管理端 — 用户启用/禁用

关联代码：[AdminUserController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminUserController.java)

## 请求

| 网关 | `PUT /api/system/user/status` |
| 直连 system | `PUT /user/status` |
| Body | `UserStatusUpdateDTO`：`userId`、`status`（0/1） |

## 审计

成功后在 **system DB** 写入 `tb_sys_operation`：`USER_STATUS`。
