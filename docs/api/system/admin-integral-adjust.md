# 管理端 — 积分手动调整

关联代码：[AdminIntegralController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminIntegralController.java)

## 请求

| 项目 | 内容 |
|------|------|
| 网关 | `POST /api/system/integral/adjust` |
| 直连 system | `POST /integral/adjust` |
| 鉴权 | 管理员 JWT |
| Body | JSON：`userId`、`amount`、`remark` |

## 审计

成功后写入 `tb_sys_operation`：`operation=INTEGRAL_MANUAL`，`remark` 含 userId、amount、原因摘要。
