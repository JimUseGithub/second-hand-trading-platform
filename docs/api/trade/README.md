# TradeService（trade-service）API 文档总览

本文档体系对应 **商品交易服务**（`second-hand-trading-platform-trade`），与代码实现保持一致。

## 1. 基础约定

| 项目 | 说明 |
|------|------|
| 服务名 | `trade-service`（Spring 应用名） |
| 默认端口 | `9203`（见 `bootstrap.yaml`） |
| 网关前缀（C 端经网关） | `/api/friend/trade/` |
| 路由裁剪 | 推荐 `StripPrefix=3`，裁剪 `/api/friend/trade` 后，下游实际路径为 `/goods/**`、`/goods-category/**`、`/order/**`、`/integral/**` 等 |
| 请求头 `Authorization` | 需登录接口：`Bearer {jwt}`，与 user-service / system-service 一致 |
| 统一响应 | `R<T>`：`code`、`msg`、`data`（见下文） |

### 1.1 通用响应结构 `R<T>`

```json
{
  "code": 1000,
  "msg": "操作成功",
  "data": null
}
```

| code | 说明 |
|------|------|
| 1000 | 成功 |
| 2000 | 服务繁忙请稍后重试 |
| 3000 | 操作失败 |
| 3001 | 未授权（未登录 / token 无效 / 身份不符） |
| 3002 | 参数校验失败 |
| 3003 | 资源不存在 |
| 3004 | 资源已存在 |
| 3201 | 该分类下存在上架或已下单商品，无法删除 |
| 3202 | 当前商品状态不允许该操作 |
| 3203 | 积分不足 |
| 3204 | 当前订单状态不允许该操作 |
| 3205 | 不能购买自己的商品 |

更多业务码见：[ResultCode.java](../../../second-hand-trading-platform-common/second-hand-trading-platform-common-core/src/main/java/com/zxj/common/core/enums/ResultCode.java)。

### 1.2 分页结构 `PageVO<T>`

| 字段 | 类型 | 说明 |
|------|------|------|
| total | number | 总记录数 |
| pages | number | 总页数 |
| list | array | 当前页数据列表 |

分页查询参数继承 `PageQuery`：`pageNo`（默认 1）、`pageSize`（默认 20）。

### 1.3 文档模板与同步校验

- 单接口 Markdown 结构见：[TEMPLATE.md](../TEMPLATE.md)
- 登记清单与一致性脚本：[_registry.json](../_registry.json)；校验：`python docs/api/scripts/verify_api_docs.py` 或 `docs/api/scripts/verify_api_docs.ps1`
- **非 `R<T>` 探活**：`HelloController` 根路径返回纯文本，**不** 纳入本目录标准接口文档与 registry。

---

## 2. 接口索引（按模块）

### 2.1 商品分类（C 端）

| 文档 | 方法 | 网关路径 | 下游路径 |
|------|------|----------|----------|
| [goods-category-list.md](./goods-category-list.md) | GET | `/api/friend/trade/goods-category/list` | `/goods-category/list` |

### 2.2 商品分类（内部，供 system / 直连调用）

> 需 **管理员** JWT；网关一般不暴露，多为 **直连 trade:9203** 或由 **system-service** 转发并携带管理员 `Authorization`。

| 文档 | 方法 | 下游路径 |
|------|------|----------|
| [inner-goods-category-list.md](./inner-goods-category-list.md) | GET | `/inner/goods-category/list` |
| [inner-goods-category-add.md](./inner-goods-category-add.md) | POST | `/inner/goods-category/add` |
| [inner-goods-category-edit.md](./inner-goods-category-edit.md) | PUT | `/inner/goods-category/edit` |
| [inner-goods-category-delete.md](./inner-goods-category-delete.md) | DELETE | `/inner/goods-category/delete` |
| [inner-goods-category-sort.md](./inner-goods-category-sort.md) | POST | `/inner/goods-category/sort` |

### 2.3 商品（C 端）

| 文档 | 方法 | 网关路径 | 下游路径 |
|------|------|----------|----------|
| [goods-list.md](./goods-list.md) | GET | `/api/friend/trade/goods/list` | `/goods/list` |
| [goods-detail.md](./goods-detail.md) | GET | `/api/friend/trade/goods/detail/{goodsId}` | `/goods/detail/{goodsId}` |
| [goods-my.md](./goods-my.md) | GET | `/api/friend/trade/goods/my` | `/goods/my` |
| [goods-my-detail.md](./goods-my-detail.md) | GET | `/api/friend/trade/goods/my/detail/{goodsId}` | `/goods/my/detail/{goodsId}` |
| [goods-publish.md](./goods-publish.md) | POST | `/api/friend/trade/goods/publish` | `/goods/publish` |
| [goods-edit.md](./goods-edit.md) | PUT | `/api/friend/trade/goods/edit` | `/goods/edit` |
| [goods-delete.md](./goods-delete.md) | DELETE | `/api/friend/trade/goods/delete` | `/goods/delete` |
| [goods-up.md](./goods-up.md) | PUT | `/api/friend/trade/goods/up` | `/goods/up` |
| [goods-down.md](./goods-down.md) | PUT | `/api/friend/trade/goods/down` | `/goods/down` |

### 2.4 订单（C 端）

| 文档 | 方法 | 网关路径 | 下游路径 |
|------|------|----------|----------|
| [order-create.md](./order-create.md) | POST | `/api/friend/trade/order/create` | `/order/create` |
| [order-list.md](./order-list.md) | GET | `/api/friend/trade/order/list` | `/order/list` |
| [order-detail.md](./order-detail.md) | GET | `/api/friend/trade/order/detail/{orderId}` | `/order/detail/{orderId}` |
| [order-confirm.md](./order-confirm.md) | PUT | `/api/friend/trade/order/confirm/{orderId}` | `/order/confirm/{orderId}` |

### 2.5 积分（C 端）

| 文档 | 方法 | 网关路径 | 下游路径 |
|------|------|----------|----------|
| [integral-balance.md](./integral-balance.md) | GET | `/api/friend/trade/integral/balance` | `/integral/balance` |
| [integral-records.md](./integral-records.md) | GET | `/api/friend/trade/integral/records` | `/integral/records` |

### 2.6 商品（内部，供 system / 直连调用）

| 文档 | 方法 | 下游路径 |
|------|------|----------|
| [inner-goods-page.md](./inner-goods-page.md) | GET | `/inner/goods/page` |
| [inner-goods-detail.md](./inner-goods-detail.md) | GET | `/inner/goods/detail/{goodsId}` |
| [inner-goods-add.md](./inner-goods-add.md) | POST | `/inner/goods/add` |
| [inner-goods-edit.md](./inner-goods-edit.md) | PUT | `/inner/goods/edit` |
| [inner-goods-delete.md](./inner-goods-delete.md) | DELETE | `/inner/goods/delete` |
| [inner-goods-status.md](./inner-goods-status.md) | PUT | `/inner/goods/status` |

### 2.7 积分（内部，供 user-service）

| 文档 | 方法 | 下游路径 |
|------|------|----------|
| [inner-integral-certification-reward.md](./inner-integral-certification-reward.md) | POST | `/inner/integral/certification/reward` |

### 2.8 订单（内部，供 user-service 评价校验）

| 文档 | 方法 | 下游路径 |
|------|------|----------|
| [inner-order-validate-credit.md](./inner-order-validate-credit.md) | GET | `/inner/order/validate-credit` |

---

## 3. 业务关联与调用顺序

### 3.1 典型 C 端用户链路

```mermaid
flowchart LR
  A[goods-category/list] --> B[goods/list 选分类浏览]
  B --> C[goods/detail 查看详情]
  D[user 登录] --> E[实名认证通过]
  E --> F[goods/publish 发布]
  F --> G[goods/my 管理我的商品]
  G --> H[goods/down 下架]
  H --> I[goods/edit 编辑]
  H --> J[goods/delete 删除]
  H --> K[goods/up 再上架]
```

- **浏览**：可先拉分类，再按 `categoryId` 拉上架商品列表，再查详情。
- **下单/收货**：`order/create` 冻结积分并生成订单；`order/confirm/{orderId}` 由买家确认收货后完成积分划转与流水（均与 **user-service** 实名校验配合，需携带同一 `Authorization`）。
- **发布/上架**：`publish`、`up` 会调用 **user-service** `GET /inner/certification/validate`（需携带用户同一套 `Authorization`），未实名或账号异常会失败。
- **编辑/删除/下架**：仅允许操作 `seller_id` 为当前登录用户的商品；**已下单**（`status=2`）不可编辑/下架/上架；**删除**仅允许 **已下架**（`status=1`）。

### 3.2 典型 B 端（system → trade）链路

```mermaid
flowchart TB
  S[管理员登录 system] --> T[携带 Admin Token]
  T --> C1[inner/goods-category/* 分类管理]
  T --> G1[inner/goods/* 全量商品管理]
  G1 --> O[source=2 官方活动]
  O --> P[使用配置 official.seller-user-id 写入 seller_id]
```

- system-service 对外接口转发 trade 时，必须把 **`Authorization: Bearer ...` 原样转发**，trade 内部通过 Redis 中的登录缓存校验 **管理员身份**。
- **官方商品**：`source=2` 时，`seller_id` 由 trade 配置 `zxj.official.seller-user-id` 决定，**不**使用请求体中的 `sellerId`。

### 3.3 与 user-service 的数据流

| 场景 | trade 行为 |
|------|------------|
| C 端发布 / 上架 | `UserCertificationClient` → OpenFeign `user-service` `GET /inner/certification/validate`（Nacos 服务发现，无硬编码 URL） |
| 实名审核通过赠分 | user-service → `POST /inner/integral/certification/reward?userId=...`（见积分内部接口文档） |

### 3.4 与数据库核心表（参见 init.sql）

- `tb_goods_category`：分类 id、名称唯一、排序。
- `tb_goods`：`status`（0 上架 / 1 下架 / 2 已下单）、`source`（1 用户 / 2 官方）。
- `tb_goods_image`：每商品多张图，`sort` 表示顺序。

---

## 4. 接口测试方案

### 4.1 测试环境配置

| 配置项 | 说明 |
|--------|------|
| trade-service | 启动后默认 `http://localhost:9203`（以 `bootstrap.yaml` 为准） |
| user-service | 与 trade 同注册到 Nacos（服务名 `user-service`），供 Feign 发现；本地直连调试可访问 `http://localhost:9202` |
| Redis | JWT 与登录态依赖 Redis，需与各服务配置一致 |
| MySQL | 执行 [init.sql](../../../deploy/dev/sql/init.sql)，保证存在 `tb_goods.source` 等字段 |
| 网关（可选） | `http://localhost:18080`，前缀 `/api/friend/trade/` |
| 网关白名单 | 未登录浏览分类/商品列表等需在 Nacos `gateway-whites.yaml` 配置（示例见 [gateway-whites.sample.yaml](../../../deploy/dev/nacos/gateway-whites.sample.yaml)） |

### 4.2 测试数据准备

1. **普通用户**：在 user-service 注册、登录，完成 **实名认证审核通过**（否则发布/上架失败）。
2. **管理员**：在 system-service 登录，取得 **管理员** JWT。
3. **分类**：首次启动 trade 若分类表为空会自动种子 7 条；也可通过内部接口新增。
4. **官方卖家用户**：`tb_user` 中存在 `user_id = zxj.official.seller-user-id`（默认 `1`），否则官方商品写入可能不符合业务预期。

### 4.3 测试用例设计（示例）

| 编号 | 模块 | 用例 | 前置条件 | 预期 |
|------|------|------|----------|------|
| TC-C-01 | 分类 | GET 分类列表 | 无 | code=1000，list 有序 |
| TC-C-02 | 商品 | GET 公开列表 | 有上架商品 | data.list 仅 status=0 |
| TC-C-03 | 商品 | POST 发布 | 用户已实名 | code=1000，库中有 goods+images |
| TC-C-04 | 商品 | POST 发布 | 未实名 | 业务失败（多为 3002 等） |
| TC-C-05 | 商品 | PUT 下架 | 本人上架商品 | status 变为 1 |
| TC-C-06 | 商品 | DELETE | 非下架 | code=3202 或失败 |
| TC-B-01 | 内部分类 | POST 新增 | 管理员 token | code=1000 |
| TC-B-02 | 内部分类 | DELETE | 分类下有上架商品 | code=3201 |
| TC-B-03 | 内部商品 | POST add source=2 | 管理员 token | seller_id=官方配置 |
| TC-B-04 | 内部商品 | DELETE | status=2 | code=3202 |

### 4.4 测试执行步骤

1. 启动 Redis、MySQL，初始化库表。
2. 启动 user-service、trade-service（及可选 gateway、system-service）。
3. 使用 **Postman / curl** 按各接口文档中的模板调用。
4. 校验 HTTP 状态码（一般为 200）、响应 JSON `code` 与 `data` 结构。
5. 需要时用 SQL 核对 `tb_goods`、`tb_goods_image`、`tb_goods_category`。

### 4.5 预期结果验证方法

- **功能**：`code === 1000` 且 `data` 与接口说明一致。
- **权限**：无 token 或错误 token 访问需登录接口 → `code=3001`。
- **管理员内部接口**：使用 **普通用户** token → `code=3001`。
- **业务规则**：删除分类、商品状态冲突等 → 对应 `3201` / `3202` 或文档所列 `msg`。

---

## 5. 单接口文档

各接口的 URL、参数、响应示例与 curl 模板见同目录下独立 `.md` 文件（上表「文档」列）。

---

## 6. 附录：SystemService 管理端转发路径（可选）

管理端经 **网关** `StripPrefix=3` 访问 system-service 时，对外路径前缀为 `/api/system/`。**独立接口文档**见 [SystemService API 总览](../system/README.md)。分类与商品转发实现见：

- `AdminGoodsCategoryController`：`/goods-category/**` → 网关 `/api/system/goods-category/**`
- `AdminGoodsController`：`/goods/**` → 网关 `/api/system/goods/**`

请求须携带 **管理员** `Authorization`，由 system 原样转发至 trade 的 `/inner/**` 接口。具体字段与 trade 内部接口一致，可参考同目录下 `inner-*.md` 文档中的 **Query/Body 定义**。
