# HTTP 全链路审计日志（分节结构化 JSON）

## 1. 为何使用 Filter 而非 HandlerInterceptor

| 能力 | `HandlerInterceptor` | `Filter` + 包装类 |
|------|---------------------|-------------------|
| 执行位置 | DispatcherServlet 映射之后 | 整条 Servlet 链最外层 |
| 读取请求体 | 困难（流已读） | `ContentCachingRequestWrapper` 在业务读取后缓存 |
| 读取响应体 | 无法拿到最终写出内容 | `ContentCachingResponseWrapper` 缓存后 `copyBodyToResponse()` |
| 异常在到达 Controller 前 | 可能不经拦截器 | Filter 的 `try/finally` 仍可记录请求侧信息 |

因此**完整请求/响应体审计**在 Servlet 栈中应使用 **最高优先级 Filter**，而不是 MVC 拦截器。

## 2. 业务服务（Servlet：system / user-center / trade）

- **类**：`com.zxj.common.security.audit.HttpAuditLoggingFilter`
- **注册**：`HttpAuditLoggingAutoConfiguration` → `FilterRegistrationBean`，`order = Ordered.HIGHEST_PRECEDENCE`（最先接请求，在 `finally` 中最晚写日志并拷贝响应体）。
- **日志 Logger**：`com.zxj.audit.http`，**INFO**，单行 **JSON**。
- **字段**（与需求对齐）：`timestamp`、`traceId`、`thread`、`threadId`、`method`、`url`、`headers`、`request`（含 `query`、`pathVariables`、`body`、`contentType` 等）、`response`（`status`、`headers`、`body`）、`cost`（毫秒）、`status`（与 HTTP 状态一致）；若从 Token 解析后 ThreadLocal 有用户，附加 `userId`。
- **异常**：
  - 调度链抛出异常：`error.type` / `error.message` / `error.phase=before_or_during_dispatch`
  - `copyBodyToResponse` 失败：`responseCopyError`，含栈与已缓存字节数

### 2.1 配置项（`application.yaml` / Nacos）

```yaml
zxj:
  http-audit:
    enabled: true                    # 关闭审计：false
    max-body-bytes: 524288           # 单段 body 写入日志的最大字符对应字节（超出截断标注）
    exclude-patterns:
      - "/actuator/**"
    sensitive-headers:
      - authorization
      - cookie
      - set-cookie
```

### 2.2 日志接入示例（Logback）

```xml
<logger name="com.zxj.audit.http" level="INFO" additivity="false">
  <appender-ref ref="AUDIT_JSON_FILE"/>
</logger>
```

### 2.3 大文件 / 流式响应

`ContentCachingResponseWrapper` 会将响应体缓存在内存中；**大文件下载**可能导致内存压力。请通过 `exclude-patterns` 排除下载路径，或关闭审计。

## 3. 网关（WebFlux）

- **类**：`com.zxj.gateway.filter.HttpAuditGatewayGlobalFilter`
- **顺序**：`Ordered.HIGHEST_PRECEDENCE`（早于 `AuthFilter` 的 `-200`）
- **同一 Logger 前缀**：`com.zxj.audit.http`；格式为 **`【网关 HTTP 审计】`** 分隔线 + 与业务侧相同的 **【请求概要】**（含 `"layer":"gateway"`）/ **【请求头】** / **【请求参数】** / **【响应头】** / **【响应体】**；**默认不采集 body**（需额外装饰响应式流，成本高）。
- **配置**：

```yaml
zxj:
  http-audit:
    gateway:
      enabled: true
      mask-headers: authorization,cookie,set-cookie
```

## 4. traceId

- 请求头优先：`X-Trace-Id`、`X-Request-Id`
- 若无则生成 `gen-{uuid}` 写入日志字段 `traceId`

## 5. 与 `TokenInterceptor` 的关系

Filter 在 MVC 拦截器**之外**；请求进入时先经审计 Filter，再经其它 Filter，最后 `DispatcherServlet` → `TokenInterceptor`。  
响应阶段在审计 Filter 的 `finally` 中打日志时，`TokenInterceptor.afterCompletion` 通常已执行，可在同一线程读取 `ThreadLocalUtil` 写入日志字段 `userId`（若存在）。
