# UserCenter（user-service）API 文档总览

对应模块：`second-hand-trading-platform-user-center`（默认端口 **9202**）。

## 1. 基础约定

| 项目 | 说明 |
|------|------|
| 网关前缀（C 端 / 普通用户） | `/api/friend/user/` |
| 路由裁剪 | 推荐 `StripPrefix=3`，裁剪 `/api/friend/user` 后，下游路径为 `/user/**`、`/certification/**`、`/credit/**`、`/file/**` |
| 内部接口 | 一般 **不经网关**，由其它服务直连 `http://{host}:9202/inner/**` |
| 统一响应 | `R<T>`（见 [trade/README.md §1.1](../trade/README.md#11-通用响应结构-rt)，错误码以全局 `ResultCode` 为准） |
| 鉴权头 | `Authorization: Bearer {jwt}`（与 trade / system 一致） |

**文档模板**：[TEMPLATE.md](../TEMPLATE.md)  
**同步校验**：[_registry.json](../_registry.json) + `python docs/api/scripts/verify_api_docs.py`

---

## 2. 用户 `/user/**`

| 文档 | 方法 | 网关路径 | 下游路径 |
|------|------|----------|----------|
| [user-register.md](./user-register.md) | POST | `/api/friend/user/user/register` | `/user/register` |
| [user-login.md](./user-login.md) | POST | `/api/friend/user/user/login` | `/user/login` |
| [user-logout.md](./user-logout.md) | DELETE | `/api/friend/user/user/logout` | `/user/logout` |
| [user-info.md](./user-info.md) | GET | `/api/friend/user/user/info` | `/user/info` |

---

## 3. 实名认证（用户端）`/certification/**`

| 文档 | 方法 | 网关路径 | 下游路径 |
|------|------|----------|----------|
| [certification-submit.md](./certification-submit.md) | POST | `/api/friend/user/certification/submit` | `/certification/submit` |
| [certification-status.md](./certification-status.md) | GET | `/api/friend/user/certification/status` | `/certification/status` |
| [certification-detail.md](./certification-detail.md) | GET | `/api/friend/user/certification/detail` | `/certification/detail` |

---

## 4. 信用体系 `/credit/**`

| 文档 | 方法 | 网关路径 | 下游路径 |
|------|------|----------|----------|
| [credit-score.md](./credit-score.md) | GET | `/api/friend/user/credit/score` | `/credit/score` |
| [credit-submit.md](./credit-submit.md) | POST | `/api/friend/user/credit/submit` | `/credit/submit` |
| [credit-records.md](./credit-records.md) | GET | `/api/friend/user/credit/records` | `/credit/records` |

---

## 5. 文件 `/file/**`

| 文档 | 方法 | 网关路径 | 下游路径 |
|------|------|----------|----------|
| [file-upload.md](./file-upload.md) | POST | `/api/friend/user/file/upload` | `/file/upload` |

---

## 6. 内部接口（通常直连 9202）

### 6.1 实名认证校验（供 trade 等）

| 文档 | 方法 | 下游路径 |
|------|------|----------|
| [inner-certification-validate.md](./inner-certification-validate.md) | GET | `/inner/certification/validate` |

### 6.2 用户管理（管理员，供 system 等）

| 文档 | 方法 | 下游路径 |
|------|------|----------|
| [inner-user-page.md](./inner-user-page.md) | GET | `/inner/user/page` |
| [inner-user-certification-detail.md](./inner-user-certification-detail.md) | GET | `/inner/user/certification/{userId}` |
| [inner-user-status.md](./inner-user-status.md) | PUT | `/inner/user/status` |
| [inner-user-certification-audit.md](./inner-user-certification-audit.md) | PUT | `/inner/user/certification/audit` |

> 内部管理接口需 **管理员** JWT；由 `InnerUserAdminController` 校验身份。

---

## 7. 关联代码索引

| 功能 | Controller |
|------|--------------|
| 用户 | [UserController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/user/UserController.java) |
| 实名（用户端） | [UserCertificationController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/certification/UserCertificationController.java) |
| 信用（用户端） | [CreditController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/credit/CreditController.java) |
| 文件 | [FileController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/file/FileController.java) |
| 内部认证 | [InnerCertificationController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/inner/InnerCertificationController.java) |
| 内部用户管理 | [InnerUserAdminController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/inner/InnerUserAdminController.java) |

### 非 `R<T>` 探活（无独立标准文档）

- [HelloController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/test/HelloController.java)：`GET /` 返回纯文本，**不** 纳入本目录单页文档与 registry。
