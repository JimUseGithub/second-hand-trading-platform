# 管理端 — 商品详情

关联代码：[AdminGoodsController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminGoodsController.java)  
下游实现（trade）：[inner-goods-detail.md](../trade/inner-goods-detail.md)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `GET` |
| **网关完整 URL** | `GET /api/system/goods/detail/{goodsId}` |
| **直连 system URL** | `GET http://{host}:9201/goods/detail/{goodsId}` |
| 鉴权 | **管理员** JWT |

## 2. 转发说明

转发至：`GET {trade-base}/inner/goods/detail/{goodsId}`。

## 3. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|------|--------|
| Authorization | Header | string | 是 | `Bearer {管理员token}` | `Bearer ...` |
| goodsId | Path | number | 是 | 商品 id | `20001` |

## 4. 响应结构

与 [goods-detail.md](../trade/goods-detail.md) 一致（任意状态均可查看）。

## 5. 测试请求模板（curl）

```bash
curl -X GET "http://localhost:18080/api/system/goods/detail/20001" ^
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN"
```
