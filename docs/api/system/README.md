# SystemService（管理端聚合）— 商品分类 / 商品 API 总览

本目录描述 **platform-management（system-service）** 对外暴露的管理接口，实现上通过 `TradeServiceClient` **转发** 至 **trade-service** 的 `/inner/goods-category/**`、`/inner/goods/**`，并将管理员请求的 `Authorization` 头原样传递。

## 1. 基础约定

| 项目 | 说明 |
|------|------|
| 服务 | `second-hand-trading-platform-system`（默认端口 **9201**，见 `bootstrap.yaml`） |
| 网关前缀 | `/api/system/` |
| 路由裁剪 | 推荐 `StripPrefix=2`，裁剪 `/api/system` 后，下游 system 实际路径为 `/sys-user/**`、`/goods-category/**`、`/goods/**`、`/dashboard/**`、`/user/**`、`/order/**`、`/integral/**` 等（以网关配置为准） |
| 鉴权 | **管理员** JWT；请求头 `Authorization: Bearer {token}` |
| 网关行为 | 路径含 `system` 时，网关要求 token 对应身份为 **管理员**（见 `AuthFilter`） |
| 统一响应 | `R<T>`，与 trade 一致（见 [trade/README.md](../trade/README.md#11-通用响应结构-rt)） |

**文档模板**：[TEMPLATE.md](../TEMPLATE.md)  
**同步校验**：[_registry.json](../_registry.json)、`python docs/api/scripts/verify_api_docs.py`

### 1.1 与 trade-service 的关系

```mermaid
flowchart LR
  Admin[管理端前端] --> GW[API Gateway]
  GW --> SYS[SystemService :9201]
  SYS --> TR[TradeService :9203]
  TR --> DB[(MySQL)]
```

- system **不直接写** 商品/分类表，仅 **HTTP 转发**。
- **业务规则、错误码、data 结构** 与 trade 内部接口一致；细节可参考 [docs/api/trade/](../trade/) 下对应 `inner-*.md`。

### 1.2 配置依赖

| 配置 | 说明 |
|------|------|
| Nacos 服务发现 | system、trade 均注册到 Nacos；通过 **OpenFeign** 按服务名 **`trade-service`**（与 `spring.application.name` 一致）调用 trade，不再使用固定 `base-url` |
| `spring-cloud-starter-loadbalancer` | Feign 与 Nacos 配合解析实例时需要（已加入 system 模块依赖） |

---

## 2. 接口索引

### 2.1 管理员账号 `/api/system/sys-user/**`

| 文档 | 方法 | 网关完整路径 | system 下游路径 |
|------|------|----------------|-----------------|
| [sys-user-login.md](./sys-user-login.md) | POST | `/api/system/sys-user/login` | `/sys-user/login` |
| [sys-user-add.md](./sys-user-add.md) | POST | `/api/system/sys-user/add` | `/sys-user/add` |
| [sys-user-info.md](./sys-user-info.md) | GET | `/api/system/sys-user/info` | `/sys-user/info` |
| [sys-user-logout.md](./sys-user-logout.md) | DELETE | `/api/system/sys-user/logout` | `/sys-user/logout` |

### 2.2 商品分类 `/api/system/goods-category/**`

| 文档 | 方法 | 网关完整路径 | system 下游路径 |
|------|------|----------------|-----------------|
| [admin-goods-category-list.md](./admin-goods-category-list.md) | GET | `/api/system/goods-category/list` | `/goods-category/list` |
| [admin-goods-category-add.md](./admin-goods-category-add.md) | POST | `/api/system/goods-category/add` | `/goods-category/add` |
| [admin-goods-category-edit.md](./admin-goods-category-edit.md) | PUT | `/api/system/goods-category/edit` | `/goods-category/edit` |
| [admin-goods-category-delete.md](./admin-goods-category-delete.md) | DELETE | `/api/system/goods-category/delete` | `/goods-category/delete` |
| [admin-goods-category-sort.md](./admin-goods-category-sort.md) | POST | `/api/system/goods-category/sort` | `/goods-category/sort` |

### 2.2 商品 `/api/system/goods/**`

| 文档 | 方法 | 网关完整路径 | system 下游路径 |
|------|------|----------------|-----------------|
| [admin-goods-page.md](./admin-goods-page.md) | GET | `/api/system/goods/page` | `/goods/page` |
| [admin-goods-detail.md](./admin-goods-detail.md) | GET | `/api/system/goods/detail/{goodsId}` | `/goods/detail/{goodsId}` |
| [admin-goods-add.md](./admin-goods-add.md) | POST | `/api/system/goods/add` | `/goods/add` |
| [admin-goods-edit.md](./admin-goods-edit.md) | PUT | `/api/system/goods/edit` | `/goods/edit` |
| [admin-goods-delete.md](./admin-goods-delete.md) | DELETE | `/api/system/goods/delete` | `/goods/delete` |
| [admin-goods-status.md](./admin-goods-status.md) | PUT | `/api/system/goods/status` | `/goods/status` |

### 2.3 数据概览 `/api/system/dashboard/**`

| 文档 | 方法 | 网关完整路径 | system 下游路径 |
|------|------|----------------|-----------------|
| [admin-dashboard-overview.md](./admin-dashboard-overview.md) | GET | `/api/system/dashboard/overview` | `/dashboard/overview` |

### 2.4 用户 `/api/system/user/**`（转发 user-service + 部分写审计）

| 文档 | 方法 | 网关完整路径 | system 下游路径 |
|------|------|----------------|-----------------|
| [admin-user-page.md](./admin-user-page.md) | GET | `/api/system/user/page` | `/user/page` |
| [admin-user-certification-detail.md](./admin-user-certification-detail.md) | GET | `/api/system/user/certification/{userId}` | `/user/certification/{userId}` |
| [admin-user-status.md](./admin-user-status.md) | PUT | `/api/system/user/status` | `/user/status` |
| [admin-user-certification-audit.md](./admin-user-certification-audit.md) | PUT | `/api/system/user/certification/audit` | `/user/certification/audit` |

### 2.5 订单 `/api/system/order/**`（转发 trade-service）

| 文档 | 方法 | 网关完整路径 | system 下游路径 |
|------|------|----------------|-----------------|
| [admin-order-page.md](./admin-order-page.md) | GET | `/api/system/order/page` | `/order/page` |
| [admin-order-detail.md](./admin-order-detail.md) | GET | `/api/system/order/detail/{orderId}` | `/order/detail/{orderId}` |

### 2.6 积分 `/api/system/integral/**`（转发 trade-service + 写审计）

| 文档 | 方法 | 网关完整路径 | system 下游路径 |
|------|------|----------------|-----------------|
| [admin-integral-adjust.md](./admin-integral-adjust.md) | POST | `/api/system/integral/adjust` | `/integral/adjust` |
| [admin-integral-user-list.md](./admin-integral-user-list.md) | GET | `/api/system/integral/user/list` | `/integral/user/list` |
| [admin-integral-records.md](./admin-integral-records.md) | GET | `/api/system/integral/records` | `/integral/records` |

---

## 3. 关联代码

- 管理员账号：[SysUserController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/sysuser/SysUserController.java)
- 分类：[AdminGoodsCategoryController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminGoodsCategoryController.java)
- 商品：[AdminGoodsController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminGoodsController.java)
- 数据概览：[AdminDashboardController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminDashboardController.java)、[AdminDashboardService.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/service/dashboard/AdminDashboardService.java)
- 用户（聚合）：[AdminUserController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminUserController.java)
- 订单（聚合）：[AdminOrderController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminOrderController.java)
- 积分（聚合）：[AdminIntegralController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminIntegralController.java)
- 操作审计：[SysOperationRecorder.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/service/audit/SysOperationRecorder.java)、[SysAuditOperation.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/service/audit/SysAuditOperation.java)
- 转发封装：[TradeServiceClient.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/integration/trade/TradeServiceClient.java)、[UserCenterServiceClient.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/integration/user/UserCenterServiceClient.java)、[TradeStatsClient.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/integration/trade/TradeStatsClient.java)（Feign：`TradeOrderAdminFeignClient`、`UserManagementFeignClient`、`TradeIntegralFeignClient` 等）
- 跨服务契约与 DTO：[second-hand-trading-platform-api](../../../second-hand-trading-platform-api/)

---

## 4. 测试要点（system 层）

> `GET /hello` 纯文本探活（非 `R<T>`）不纳入本目录标准单页文档与 [_registry.json](../_registry.json)。

1. 先 **管理员登录** system：`POST /api/system/sys-user/login`，取得 `token`。
2. 调用本目录各接口时携带 `Authorization: Bearer {token}`。
3. 确保 **trade-service**、**user-service** 已在 **Nacos** 注册且网络可达（数据概览会同时调用二者）。
4. 若返回 `2000` 或连接异常，优先检查 trade 是否存活、网络与配置。

更完整的端到端测试方案见 [trade/README.md §4](../trade/README.md#4-接口测试方案)。
