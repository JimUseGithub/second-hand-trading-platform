# 管理端 — 删除分类

关联代码：[AdminGoodsCategoryController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminGoodsCategoryController.java)  
下游实现（trade）：[inner-goods-category-delete.md](../trade/inner-goods-category-delete.md)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `DELETE` |
| **网关完整 URL** | `DELETE /api/system/goods-category/delete?categoryId={id}` |
| **直连 system URL** | `DELETE http://{host}:9201/goods-category/delete?categoryId={id}` |
| 鉴权 | 管理员 JWT |

## 2. 转发说明

转发至：`DELETE {trade-base}/inner/goods-category/delete?categoryId=...`

## 3. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|------|--------|
| Authorization | Header | string | 是 | `Bearer {管理员token}` | `Bearer ...` |
| categoryId | Query | number | 是 | 分类 id | `1001` |

## 4. 业务规则（trade 侧）

分类下存在 **上架或已下单** 商品时不可删，可能返回 `code=3201`。

## 5. 测试请求模板（curl）

```bash
curl -X DELETE "http://localhost:18080/api/system/goods-category/delete?categoryId=1001" ^
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN"
```
