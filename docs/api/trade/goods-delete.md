# 删除自己的商品（仅已下架）

关联代码：[GoodsController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/goods/GoodsController.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `DELETE` |
| 网关完整 URL | `DELETE /api/friend/trade/goods/delete?goodsId={id}` |
| 鉴权 | 是，普通用户 JWT |

## 2. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|------|--------|
| Authorization | Header | string | 是 | `Bearer {用户token}` | `Bearer ...` |
| goodsId | Query | number | 是 | 商品 id | `20001` |

## 3. 业务规则

- 仅 **本人** 商品。
- 仅 **已下架（status=1）** 可删除；上架或已下单不可删。

## 4. 响应结构

`R<Void>`

| code | 说明 |
|------|------|
| 1000 | 成功 |
| 3001 | 未授权 / 非本人 |
| 3202 | 状态不允许删除 |

## 5. 成功示例

```json
{
  "code": 1000,
  "msg": "操作成功",
  "data": null
}
```

## 6. 失败示例

```json
{
  "code": 3202,
  "msg": "当前商品状态不允许该操作",
  "data": null
}
```

## 7. 测试请求模板（curl）

```bash
curl -X DELETE "http://localhost:18080/api/friend/trade/goods/delete?goodsId=20001" ^
  -H "Authorization: Bearer YOUR_USER_TOKEN"
```
