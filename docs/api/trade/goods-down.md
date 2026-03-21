# 下架自己的商品

关联代码：[GoodsController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/goods/GoodsController.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `PUT` |
| 网关完整 URL | `PUT /api/friend/trade/goods/down?goodsId={id}` |
| 鉴权 | 是，普通用户 JWT |

## 2. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|------|--------|
| Authorization | Header | string | 是 | `Bearer {用户token}` | `Bearer ...` |
| goodsId | Query | number | 是 | 商品 id | `20001` |

## 3. 业务规则

- 仅本人商品。
- 当前须为 **上架（0）**；已下单（2）不可下架（与实现一致：已下单不可改状态）。

## 4. 响应结构

`R<Void>`，`3202` 表示状态不允许。

## 5. 测试请求模板（curl）

```bash
curl -X PUT "http://localhost:18080/api/friend/trade/goods/down?goodsId=20001" ^
  -H "Authorization: Bearer YOUR_USER_TOKEN"
```
