# second-hand-trading-platform-api

微服务 **RPC 契约层**：供 consumer 依赖的 **OpenFeign 接口** 与 **跨服务 DTO/VO**（与 `trade-service` 内部 `/inner/**` 等路径对齐）。

## 约定

| 项目 | 说明 |
|------|------|
| Feign 服务名 | `trade-service`（与 `trade` 模块 `bootstrap.yaml` 中 `spring.application.name` 一致） |
| 包结构 | `com.zxj.api.trade.client` — Feign；`com.zxj.api.trade.dto` / `vo` — 模型 |
| 消费者 | `second-hand-trading-platform-user-center`（如积分赠送）、`second-hand-trading-platform-system`（管理端转发） |
| 提供者 | `second-hand-trading-platform-trade` 实现接口逻辑；Controller 入参/出参使用本模块类型，避免重复定义 |

## 依赖

- `common-core`：`R`、`PageVO`、`PageQuery`、`HttpConstants`
- `spring-cloud-starter-openfeign`：声明 Feign 客户端

消费者在启动类上增加：`@EnableFeignClients(basePackages = "com.zxj.api.trade.client")`，并引入 **`spring-cloud-starter-loadbalancer`**（与 Nacos 联用）。
