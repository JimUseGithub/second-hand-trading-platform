# 我的商品详情

关联代码：[GoodsController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/goods/GoodsController.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `GET` |
| 网关完整 URL | `GET /api/friend/trade/goods/my/detail/{goodsId}` |
| 直连下游 URL | `GET http://{host}:9203/goods/my/detail/{goodsId}` |
| 鉴权 | 是，普通用户 JWT |

## 2. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|------|--------|
| Authorization | Header | string | 是 | `Bearer {用户token}` | `Bearer ...` |
| goodsId | Path | number | 是 | 商品 id | `20001` |

## 3. 业务规则

仅可查看 **本人** `seller_id` 的商品；可包含下架、已下单等状态。

## 4. 响应结构

同 [goods-detail.md](./goods-detail.md) 的 `GoodsDetailVO`。

## 5. 成功 / 失败示例

成功同商品详情；非本人或无权限：

```json
{
  "code": 3001,
  "msg": "未授权",
  "data": null
}
```

## 6. 测试请求模板（curl）

```bash
curl -X GET "http://localhost:18080/api/friend/trade/goods/my/detail/20001" ^
  -H "Authorization: Bearer YOUR_USER_TOKEN"
```
