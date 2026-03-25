# 内部接口 — 用户统计概览

供 **system-service** 调用。需管理员身份（与 `/inner/user/page` 一致）。

关联代码：[InnerUserAdminController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/inner/InnerUserAdminController.java)

## 请求

| 项目 | 内容 |
|------|------|
| 方法 | `GET` |
| 路径 | `/inner/user/stats/overview` |
| Header | `Authorization: Bearer {管理员 token}` |

## 响应 `data`

| 字段 | 类型 | 说明 |
|------|------|------|
| userTotal | string | `tb_user` 行数 |

Feign：`com.zxj.api.user.client.UserManagementFeignClient#statsOverview`
