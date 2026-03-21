# 管理端 — 批量排序分类

关联代码：[AdminGoodsCategoryController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminGoodsCategoryController.java)  
DTO：`TradeGoodsCategorySortDTO`（`items[].categoryId`、`items[].sort`）  
下游实现（trade）：[inner-goods-category-sort.md](../trade/inner-goods-category-sort.md)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `POST` |
| **网关完整 URL** | `POST /api/system/goods-category/sort` |
| **直连 system URL** | `POST http://{host}:9201/goods-category/sort` |
| Content-Type | `application/json` |
| 鉴权 | 管理员 JWT |

## 2. 转发说明

转发至：`POST {trade-base}/inner/goods-category/sort`。

## 3. JSON Body

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| items | array | 是 | 每项含 `categoryId`、`sort` |

## 4. 测试请求模板（curl）

```bash
curl -X POST "http://localhost:18080/api/system/goods-category/sort" ^
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN" ^
  -H "Content-Type: application/json" ^
  -d "{\"items\":[{\"categoryId\":1001,\"sort\":1},{\"categoryId\":1002,\"sort\":2}]}"
```
