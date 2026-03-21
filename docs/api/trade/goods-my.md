# 我的商品分页

关联代码：[GoodsController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/goods/GoodsController.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `GET` |
| 网关完整 URL | `GET /api/friend/trade/goods/my` |
| 直连下游 URL | `GET http://{host}:9203/goods/my` |
| 鉴权 | 是，**普通用户** JWT |

## 2. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|------|--------|
| Authorization | Header | string | 是 | `Bearer {用户token}` | `Bearer ...` |
| pageNo | Query | number | 否 | 默认 1 | `1` |
| pageSize | Query | number | 否 | 默认 20 | `10` |
| status | Query | number | 否 | 0 上架 / 1 下架 / 2 已下单；不传查全部 | `1` |

## 3. 响应结构

同 [goods-list.md](./goods-list.md) 的 `PageVO` + `GoodsListItemVO`（可包含下架、已下单等状态）。

## 4. 成功示例

```json
{
  "code": 1000,
  "msg": "操作成功",
  "data": {
    "total": 2,
    "pages": 1,
    "list": []
  }
}
```

## 5. 失败示例

非普通用户或 token 无效：

```json
{
  "code": 3001,
  "msg": "未授权",
  "data": null
}
```

## 6. 测试请求模板（curl）

```bash
curl -X GET "http://localhost:18080/api/friend/trade/goods/my?pageNo=1&pageSize=10&status=1" ^
  -H "Authorization: Bearer YOUR_USER_TOKEN"
```
