# 删除商品（内部 / 管理员）

关联代码：[InnerGoodsController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/inner/InnerGoodsController.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `DELETE` |
| 下游 URL | `DELETE http://{host}:9203/inner/goods/delete?goodsId={id}` |
| 鉴权 | 是，管理员 JWT |

## 2. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|------|--------|
| Authorization | Header | string | 是 | `Bearer {管理员token}` | `Bearer ...` |
| goodsId | Query | number | 是 | 商品 id | `20001` |

## 3. 业务规则

**已下单（status=2）** 的商品 **不可删除**（保护订单数据）。

## 4. 响应结构

`R<Void>`

| code | 说明 |
|------|------|
| 1000 | 成功 |
| 3003 | 商品不存在 |
| 3202 | 已下单不可删 |

## 5. 失败示例

```json
{
  "code": 3202,
  "msg": "当前商品状态不允许该操作",
  "data": null
}
```

## 6. 测试请求模板（curl）

```bash
curl -X DELETE "http://localhost:9203/inner/goods/delete?goodsId=20001" ^
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN"
```
