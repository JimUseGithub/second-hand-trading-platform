# 管理端 — 实名认证审核

关联代码：[AdminUserController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminUserController.java)

## 请求

| Method | `PUT` |
| 网关 | `PUT /api/system/user/certification/audit` |
| 直连 system | `PUT /user/certification/audit` |
| Body | `UserCertificationAuditDTO` |

## 审计

成功后在 `tb_sys_operation`：`CERTIFICATION_AUDIT`。
