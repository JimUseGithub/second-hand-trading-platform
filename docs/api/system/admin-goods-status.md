# 管理端 — 强制上下架

关联代码：[AdminGoodsController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminGoodsController.java)  
DTO：`TradeInnerGoodsStatusDTO`  
下游实现（trade）：[inner-goods-status.md](../trade/inner-goods-status.md)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `PUT` |
| **网关完整 URL** | `PUT /api/system/goods/status` |
| **直连 system URL** | `PUT http://{host}:9201/goods/status` |
| Content-Type | `application/json` |
| 鉴权 | **管理员** JWT |

## 2. 转发说明

转发至：`PUT {trade-base}/inner/goods/status`。

## 3. JSON Body

| 字段 | 类型 | 必填 | 说明 | 示例值 |
|------|------|------|------|--------|
| goodsId | string | 是 | 商品 id | `"20001"` |
| status | number | 是 | **仅允许 0 上架 或 1 下架** | `1` |

## 4. 业务规则

**已下单（status=2）** 不可通过本接口改上下架。

## 5. 响应结构

`R<Void>`。详见 [inner-goods-status.md](../trade/inner-goods-status.md)。

## 6. 测试请求模板（curl）

```bash
curl -X PUT "http://localhost:18080/api/system/goods/status" ^
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN" ^
  -H "Content-Type: application/json" ^
  -d "{\"goodsId\":20001,\"status\":1}"
```
