# 商品详情（内部 / 管理员）

关联代码：[InnerGoodsController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/inner/InnerGoodsController.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `GET` |
| 下游 URL | `GET http://{host}:9203/inner/goods/detail/{goodsId}` |
| 鉴权 | 是，管理员 JWT |

## 2. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|------|--------|
| Authorization | Header | string | 是 | `Bearer {管理员token}` | `Bearer ...` |
| goodsId | Path | number | 是 | 商品 id | `20001` |

## 3. 响应结构

同 [goods-detail.md](./goods-detail.md)（任意状态均可查看）。

## 4. 测试请求模板（curl）

```bash
curl -X GET "http://localhost:9203/inner/goods/detail/20001" ^
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN"
```
