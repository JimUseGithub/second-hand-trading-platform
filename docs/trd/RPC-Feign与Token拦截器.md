# Spring MVC 拦截器 vs OpenFeign RPC：执行边界与 Token 上下文

## 1. 执行机制对照

| 机制 | 作用范围 | 典型用途 | 在本项目中的位置 |
|------|----------|----------|------------------|
| **HandlerInterceptor**（如 `TokenInterceptor`） | **本服务**内，DispatcherServlet 映射到 Controller **之前/之后** | 解析 `Authorization`、写 `ThreadLocal`、续期 Redis | `common-security` → `WebMvcConfig` 注册，`/**` 排除 `/**/login` |
| **Servlet Filter** | 整个 Servlet 链，早于 Spring MVC | 网关侧鉴权、全局编码 | `gateway`：`AuthFilter` |
| **Feign RequestInterceptor** | **发起** Feign HTTP 客户端请求 **之前**，修改即将发出的 Template | 统一加 Header、TraceId | 本项目以 **接口 `@RequestHeader` + `TradeServiceClient.resolveAuthorization`** 为主，可按需再增加全局 Interceptor |
| **Feign 接口方法参数** | 每次调用显式传入 | 透传 `Authorization` | `second-hand-trading-platform-api` 中 `TradeGoodsInnerFeignClient` 等 |

### 1.1 关键结论（边界）

1. **HandlerInterceptor 不会在“调用方服务”里因 Feign 而触发**：Feign 在 **system** 进程里只是发 HTTP；**trade** 进程收到新请求后，**trade 自己的** `TokenInterceptor` 才会执行。
2. **ThreadLocal 不跨进程、不跨 HTTP 请求**：system 请求线程上的 `ThreadLocal` 与 trade 处理 Feign 命中接口的线程 **完全无关**；必须在 **trade 入口请求** 上再次解析 Header 或读 Redis。
3. **ClientHttpRequestInterceptor** 仅作用于 `RestTemplate` 等客户端，**不是** Feign 的 `RequestInterceptor`；OpenFeign 使用 `feign.RequestInterceptor`。

---

## 2. “用户缓存为空 / 授权失败”常见根因

### 2.1 trade 侧 `getLoginUserCacheFromContext()` 为 null

`TokenService#getLoginUserCacheFromContext()` 依赖：

- `ThreadLocalUtil.getUserKey()` **非空**（由 `TokenInterceptor` 在解析 JWT 成功后写入）；
- Redis 中存在 `LOGIN_TOKEN_KEY + userKey` 对应 `LoginUserCache`。

**典型原因：**

| 现象 | 可能原因 |
|------|----------|
| `userKey` 一直为 null | 请求 **未带** `Authorization`；或 Header 格式与 `TokenInterceptor#getToken` 不一致；或 JWT 解析失败（含 **各服务 `zxj.jwt.token.secret` 不一致**） |
| `userKey` 有值但 cache 为 null | Redis **未共享**（库 index/实例不一致）；会话已过期被删；登录未走写入 Redis 的流程 |
| system 已带 token，trade 仍失败 | Feign **未把** `Authorization` 发到 trade；或 trade 未收到（代理剥离 Header） |

### 2.2 Postman → `/api/system/goods/add`

链路：Postman →（网关）→ **system** `AdminGoodsController` → `TradeServiceClient` → **Feign** → **trade** `InnerGoodsController` → `AdminAuthSupport.assertAdmin()`。

修复后行为要点：

- **system**：`TradeServiceClient#resolveAuthorization` 在方法参数为空时，从 `RequestContextHolder` 当前请求再取 `Authorization`，减少“参数未绑定但请求头实际存在”的漏传。
- **trade**：`AdminAuthSupport` 在 ThreadLocal 无有效管理员缓存时，从当前 `HttpServletRequest` 读取 `Authorization`，**手动解析 JWT + 读 Redis**，校验管理员后 **回填 ThreadLocal**，与拦截器成功路径对齐。

---

## 3. 已实现代码（兜底）

| 位置 | 说明 |
|------|------|
| `trade/.../AdminAuthSupport.java` | `assertAdmin()`：先 `getLoginUserCacheFromContext()`，失败则从 `Authorization` 兜底解析并写回 `ThreadLocal` |
| `system/.../TradeServiceClient.java` | `resolveAuthorization()`：显式 token 优先，否则读当前 Servlet 请求头 |
| `system/.../AdminGoods*Controller.java` | `@RequestHeader(..., required = false)`，避免仅因绑定问题导致无法进入转发逻辑（**trade 仍会对内部接口做管理员校验**） |

### 3.1 未携带 Token

- Feign 可不传 `Authorization`（或值为空），**trade 内部管理接口**仍会 `assertAdmin` 失败并返回未授权；**不中断**的是 **system 与 Feign 调用链本身**（不因 NPE 崩溃）。
- 如 `POST /inner/integral/certification/reward` 等 **无** `assertAdmin` 的接口，可无 Token 调用（需注意生产上应加固，本文不展开）。

---

## 4. 调试清单

### 4.1 配置与注册

- [ ] `system` / `user-center`：`@EnableFeignClients(basePackages = "com.zxj.api.trade.client")`
- [ ] `spring-cloud-starter-loadbalancer` + Nacos 中 **`trade-service`** 实例可用
- [ ] **各服务** `zxj.jwt.token.secret` 与签发 Token 时一致（与 `TokenInterceptor` 使用同一 secret）
- [ ] **各服务** Redis 配置一致，且登录时写入的 `LoginUserCache` 键可被 trade 读到

### 4.2 建议日志埋点（按需打开 DEBUG）

| 类 | 建议 |
|----|------|
| `TokenInterceptor` | 已有 `preHandle` URI debug；可对 `/inner/` 在 claims==null 时打 **debug**：打印是否带 Authorization（勿打完整 token） |
| `AdminAuthSupport` | 已增加兜底分支 **debug** 日志 |
| `TradeServiceClient` | 从 RequestContext 补全 Authorization 时 **debug** |
| Feign | `logging.level.com.zxj.api.trade.client=DEBUG` 或定义 `Logger.Level` Bean（仅开发环境） |

### 4.3 验证用例（手工 / 自动化）

| 场景 | 预期 |
|------|------|
| Postman 带 `Authorization: Bearer {管理员token}` 调 `/api/system/goods/add` | system 200 或业务码；trade 侧 `assertAdmin` 通过 |
| 故意不传 Authorization | trade 返回未授权（或业务失败码），无 JVM 异常 |
| 仅 JWT 合法但 Redis 无缓存 | 兜底解析后仍 `cache==null` → 未授权 |
| 普通用户 token | `identity!=ADMIN` → 未授权 |
| 直连 trade `POST .../inner/goods/add` 带管理员 Token | 与经 system 转发行为一致（同 Redis、同 secret） |

---

## 5. 拦截器“是否触发”的自检方法

在 **trade** 对任意受拦截路径打一个请求：

1. 断点打在 `TokenInterceptor#preHandle`：应进入；无 Token 时应 early return 且 **不写** ThreadLocal。
2. 有 Token 且 secret 正确：应写入 `userId`/`userKey`；`afterCompletion` 应 `ThreadLocalUtil.remove()`。

**注意**：若你在 `assertAdmin` 中通过兜底写入了 ThreadLocal，`afterCompletion` 仍会清理，**不会**泄漏到下一个请求（与现有拦截器行为一致）。

---

## 6. 参考类路径

- `com.zxj.common.security.interceptor.TokenInterceptor`
- `com.zxj.common.security.config.WebMvcConfig`
- `com.zxj.common.security.service.TokenService`
- `com.zxj.trade.support.AdminAuthSupport`
- `com.zxj.system.integration.trade.TradeServiceClient`
- `com.zxj.api.trade.client.TradeGoodsInnerFeignClient`
