# API 接口文档索引

文档根目录：**`docs/api/`**。按 **微服务 / 业务域** 分子目录，与网关 `StripPrefix` 后的下游路径层级对应。

## 规范与校验

| 资源 | 说明 |
|------|------|
| [TEMPLATE.md](./TEMPLATE.md) | 统一 Markdown 模板（适用于返回 `R<T>` 的业务接口） |
| [_registry.json](./_registry.json) | 已建档接口清单（相对路径 + 校验 token） |
| [scripts/verify_api_docs.py](./scripts/verify_api_docs.py) | 一致性校验（需 Python）：`python docs/api/scripts/verify_api_docs.py` |
| [scripts/verify_api_docs.ps1](./scripts/verify_api_docs.ps1) | 同上（无需 Python）：`powershell -ExecutionPolicy Bypass -File docs/api/scripts/verify_api_docs.ps1` |

**不纳入标准文档**：各模块 `HelloController` 等 **纯文本探活**（非 `R<T>`），见各服务 README 说明。

---

## 服务总览

| 目录 | 服务 | 典型网关前缀 | README |
|------|------|----------------|--------|
| [user-center/](./user-center/) | user-service（:9202） | `/api/friend/user/` | [user-center/README.md](./user-center/README.md) |
| [trade/](./trade/) | trade-service（:9203） | `/api/friend/trade/` | [trade/README.md](./trade/README.md) |
| [system/](./system/) | system-service（:9201） | `/api/system/` | [system/README.md](./system/README.md) |

---

## 按资源类型速查

| 资源 | 文档位置 |
|------|----------|
| 用户注册 / 登录 / 登出 / 信息 | [user-center/user-*.md](./user-center/) |
| 实名认证（用户端 + 内部校验） | [user-center/certification-*.md](./user-center/)、[inner-certification-validate.md](./user-center/inner-certification-validate.md) |
| 用户管理（内部，管理员） | [user-center/inner-user-*.md](./user-center/) |
| 文件上传 | [user-center/file-upload.md](./user-center/file-upload.md) |
| 商品 / 分类（C 端 + inner） | [trade/goods-*.md](./trade/)、[trade/inner-*.md](./trade/) |
| 管理员登录与商品运营 | [system/sys-user-*.md](./system/)、[system/admin-*.md](./system/) |

---

## 增量维护流程

1. 修改或新增 Controller / DTO。  
2. 在对应服务目录下新增或更新单页 `.md`（遵循 [TEMPLATE.md](./TEMPLATE.md)）。  
3. 更新该服务的 `README.md` 索引表。  
4. 在 [_registry.json](./_registry.json) 中增加 `entries` 项（`doc` + `tokens`）。  
5. 运行 `python docs/api/scripts/verify_api_docs.py` 或 `verify_api_docs.ps1`。
