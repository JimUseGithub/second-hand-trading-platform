# 管理端 — 商品分页

关联代码：[AdminGoodsController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminGoodsController.java)  
Query DTO：`TradeInnerGoodsPageQueryDTO`  
下游实现（trade）：[inner-goods-page.md](../trade/inner-goods-page.md)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `GET` |
| **网关完整 URL** | `GET /api/system/goods/page` |
| **直连 system URL** | `GET http://{host}:9201/goods/page` |
| Content-Type | 无 Body |
| 鉴权 | **管理员** JWT |

## 2. 转发说明

system 将请求转发至：`GET {trade-base}/inner/goods/page`，并透传请求头 `Authorization`。

## 3. 请求参数（Query）

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| Authorization | Header string | 是 | `Bearer {管理员token}` | `Bearer ...` |
| pageNo | number | 否 | 默认 1 | `1` |
| pageSize | number | 否 | 默认 20 | `10` |
| categoryId | string | 否 | 分类筛选 | `"1001"` |
| keyword | string | 否 | 标题模糊 | `教材` |
| status | number | 否 | 0 上架 / 1 下架 / 2 已下单 | `0` |
| source | number | 否 | 1 用户 / 2 官方 | `2` |
| sellerId | string | 否 | 卖家用户 id | `"5001"` |

## 4. 响应结构

`R<PageVO<...>>`，与 trade 内部接口一致；字段说明见 [inner-goods-page.md](../trade/inner-goods-page.md) 及 [goods-list.md](../trade/goods-list.md)。

## 5. 测试请求模板（curl）

经网关：

```bash
curl -X GET "http://localhost:18080/api/system/goods/page?pageNo=1&pageSize=10&status=0&source=1" ^
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN"
```

直连 system：

```bash
curl -X GET "http://localhost:9201/goods/page?pageNo=1&pageSize=10" ^
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN"
```
