# 管理端 — 新增商品

关联代码：[AdminGoodsController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminGoodsController.java)  
DTO：`TradeInnerGoodsAddDTO`（与 trade `InnerGoodsAddDTO` 字段对齐）  
下游实现（trade）：[inner-goods-add.md](../trade/inner-goods-add.md)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `POST` |
| **网关完整 URL** | `POST /api/system/goods/add` |
| **直连 system URL** | `POST http://{host}:9201/goods/add` |
| Content-Type | `application/json` |
| 鉴权 | **管理员** JWT |

## 2. 转发说明

转发至：`POST {trade-base}/inner/goods/add`，Body 与 `Authorization` 透传。

## 3. JSON Body

| 字段 | 类型 | 必填 | 说明 | 示例值 |
|------|------|------|------|--------|
| categoryId | string | 是 | 分类 id | `"1001"` |
| title | string | 是 | 10～30 字符 | `官方二手书回收活动说明` |
| conditionLevel | number | 是 | 1～10 | `5` |
| price | number | 是 | 积分价格，须 ≥1 | `1` |
| detail | string | 是 | 20～200 字符 | `平台官方活动说明文案，请补充到二十字以上满足校验。` |
| tradeType | number | 是 | 1 或 2 | `1` |
| images | array[string] | 是 | 1～5 张 | `["file/official/1.jpg"]` |
| source | number | 是 | 1 普通（须 sellerId）/ 2 官方 | `2` |
| sellerId | string | 条件 | **source=1 时必填** | `"5001"` |
| status | number | 否 | 0 上架 / 1 下架，默认 0 | `0` |

**官方活动（source=2）**：`sellerId` 忽略，实际 `seller_id` 使用 trade 配置 `zxj.official.seller-user-id`。

## 4. 响应结构

`R<Void>`。失败示例见 [inner-goods-add.md](../trade/inner-goods-add.md)。

## 5. 测试请求模板（curl）

```bash
curl -X POST "http://localhost:18080/api/system/goods/add" ^
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN" ^
  -H "Content-Type: application/json" ^
  -d "{\"categoryId\":1001,\"title\":\"官方二手书回收活动说明文案\",\"conditionLevel\":5,\"price\":1,\"detail\":\"平台官方活动说明文案，请补充到二十字以上满足校验要求。\",\"tradeType\":1,\"images\":[\"file/official/1.jpg\"],\"source\":2,\"status\":0}"
```
