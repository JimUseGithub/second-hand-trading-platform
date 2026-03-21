# API 文档统一模板（`R<T>` 业务接口）

本仓库中 **符合** 以下条件的 HTTP 接口，应在 `docs/api/` 下建立独立 Markdown，并按本节结构编写，便于检索与机器校验：

| 条件 | 说明 |
|------|------|
| 统一响应 | 返回 `com.zxj.common.core.domain.R<T>`（JSON：`code` / `msg` / `data`） |
| 稳定契约 | 路径与方法由 `@RequestMapping` / `@*Mapping` 明确，可供前端或其它服务调用 |
| 非纯探活 | 非仅返回纯文本/HTML 的探针（此类 **不纳入** 标准文档与 `_registry.json`） |

## 推荐文档结构

```markdown
# {中文标题}

关联代码：[XxxController.java](相对路径到模块源码)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `GET` / `POST` / `PUT` / `DELETE` |
| 网关完整 URL | （若经网关：`/api/...`；内部接口可写「无网关，仅内网」） |
| 直连服务 URL | `http://{host}:{port}{下游路径}` |
| Content-Type | `application/json` / `multipart/form-data` / 无 Body |
| 鉴权 | 否 / 普通用户 JWT / 管理员 JWT |

## 2. 业务说明（可选）

简述校验规则、状态机、与其它接口的调用关系。

## 3. 请求参数

### Query / Path / Header 表格

| 参数名 | 位置 | 类型 | 必填 | 说明 | 示例值 |

### JSON Body（如有）

| 字段 | 类型 | 必填 | 说明 | 示例值 |

## 4. 响应结构

说明 `R<T>` 中 `data` 的类型与主要字段；可引用同模块其它文档避免重复。

## 5. 成功示例

\`\`\`json
\`\`\`

## 6. 失败示例（可选）

\`\`\`json
\`\`\`

## 7. 测试请求模板（curl）

\`\`\`bash
\`\`\`
```

## 目录与命名

| 规则 | 示例 |
|------|------|
| 按 **微服务** 分目录 | `trade/`、`system/`、`user-center/` |
| 文件名 **小写 + 连字符**，与资源动作一致 | `goods-list.md`、`inner-user-page.md` |
| 在各自 `README.md` 中维护 **索引表**（方法、网关路径、下游路径、文档链接） | 见各服务 README |

## 同步校验

新增或变更接口时：

1. 更新对应 `.md`；
2. 在 [`_registry.json`](./_registry.json) 中增加/修改条目；
3. 运行校验（自仓库根目录）：
   - `python docs/api/scripts/verify_api_docs.py`，或
   - `powershell -ExecutionPolicy Bypass -File docs/api/scripts/verify_api_docs.ps1`

## 不符合本模板的接口

- 返回 **纯字符串/HTML** 的探活（如各模块 `HelloController`）**不** 建立标准 API 文档，也 **不** 写入 `_registry.json`。
- 若代码与文档冲突，**以 Controller 与 DTO 为准** 修正文档。
