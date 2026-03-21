# 管理端 — 删除商品

关联代码：[AdminGoodsController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminGoodsController.java)  
下游实现（trade）：[inner-goods-delete.md](../trade/inner-goods-delete.md)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `DELETE` |
| **网关完整 URL** | `DELETE /api/system/goods/delete?goodsId={id}` |
| **直连 system URL** | `DELETE http://{host}:9201/goods/delete?goodsId={id}` |
| 鉴权 | **管理员** JWT |

## 2. 转发说明

转发至：`DELETE {trade-base}/inner/goods/delete?goodsId=...`

## 3. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|------|--------|
| Authorization | Header | string | 是 | `Bearer {管理员token}` | `Bearer ...` |
| goodsId | Query | number | 是 | 商品 id | `20001` |

## 4. 业务规则

**已下单（status=2）** 的商品不可删除；可能返回 `code=3202`。

## 5. 响应结构

`R<Void>`。错误码表见 [inner-goods-delete.md](../trade/inner-goods-delete.md)。

## 6. 测试请求模板（curl）

```bash
curl -X DELETE "http://localhost:18080/api/system/goods/delete?goodsId=20001" ^
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN"
```
