# 强制上下架（内部 / 管理员）

关联代码：[InnerGoodsController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/inner/InnerGoodsController.java)  
DTO：[InnerGoodsStatusDTO.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/domain/goods/dto/InnerGoodsStatusDTO.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `PUT` |
| 下游 URL | `PUT http://{host}:9203/inner/goods/status` |
| Content-Type | `application/json` |
| 鉴权 | 是，管理员 JWT |

## 2. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 |
|--------|------|------|------|------|
| Authorization | Header | string | 是 | `Bearer {管理员token}` |

### JSON Body

| 字段 | 类型 | 必填 | 说明 | 示例值 |
|------|------|------|------|--------|
| goodsId | string | 是 | 商品 id | `"20001"` |
| status | number | 是 | **仅允许 0 上架 或 1 下架** | `1` |

## 3. 业务规则

**已下单（status=2）** 不可通过本接口修改上下架状态。

## 4. 响应结构

`R<Void>`

## 5. 测试请求模板（curl）

```bash
curl -X PUT "http://localhost:9203/inner/goods/status" ^
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN" ^
  -H "Content-Type: application/json" ^
  -d "{\"goodsId\":20001,\"status\":1}"
```
