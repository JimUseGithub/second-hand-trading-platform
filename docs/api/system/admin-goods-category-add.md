# 管理端 — 新增分类

关联代码：[AdminGoodsCategoryController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminGoodsCategoryController.java)  
DTO：`TradeGoodsCategoryAddDTO`  
下游实现（trade）：[inner-goods-category-add.md](../trade/inner-goods-category-add.md)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `POST` |
| **网关完整 URL** | `POST /api/system/goods-category/add` |
| **直连 system URL** | `POST http://{host}:9201/goods-category/add` |
| Content-Type | `application/json` |
| 鉴权 | 管理员 JWT |

## 2. 转发说明

转发至：`POST {trade-base}/inner/goods-category/add`，Body 与 Header 透传。

## 3. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|------|--------|
| Authorization | Header | string | 是 | `Bearer {管理员token}` | `Bearer ...` |

### JSON Body

| 字段 | 类型 | 必填 | 说明 | 示例值 |
|------|------|------|------|--------|
| name | string | 是 | 分类名称，最多 4 字符 | `文具` |
| sort | number | 否 | 排序，越小越靠前；不传默认 0 | `10` |

## 4. 响应结构

`R<Void>`。错误码与 trade 一致（如 `3004` 名称已存在）。

## 5. 测试请求模板（curl）

```bash
curl -X POST "http://localhost:18080/api/system/goods-category/add" ^
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN" ^
  -H "Content-Type: application/json" ^
  -d "{\"name\":\"文具\",\"sort\":10}"
```
