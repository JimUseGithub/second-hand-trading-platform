# 管理端 — 编辑分类

关联代码：[AdminGoodsCategoryController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminGoodsCategoryController.java)  
DTO：`TradeGoodsCategoryEditDTO`  
下游实现（trade）：[inner-goods-category-edit.md](../trade/inner-goods-category-edit.md)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `PUT` |
| **网关完整 URL** | `PUT /api/system/goods-category/edit` |
| **直连 system URL** | `PUT http://{host}:9201/goods-category/edit` |
| Content-Type | `application/json` |
| 鉴权 | 管理员 JWT |

## 2. 转发说明

转发至：`PUT {trade-base}/inner/goods-category/edit`。

## 3. JSON Body

| 字段 | 类型 | 必填 | 说明 | 示例值 |
|------|------|------|------|--------|
| categoryId | string | 是 | 分类 id | `"1001"` |
| name | string | 是 | 新名称，最多 4 字符 | `教辅` |
| sort | number | 是 | 新排序值 | `2` |

## 4. 响应结构

`R<Void>`。

## 5. 测试请求模板（curl）

```bash
curl -X PUT "http://localhost:18080/api/system/goods-category/edit" ^
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN" ^
  -H "Content-Type: application/json" ^
  -d "{\"categoryId\":1001,\"name\":\"教辅\",\"sort\":2}"
```
