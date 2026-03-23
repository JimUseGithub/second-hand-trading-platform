# 商品分页（内部 / 管理员）

关联代码：[InnerGoodsController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/inner/InnerGoodsController.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `GET` |
| 下游 URL | `GET http://{host}:9203/inner/goods/page` |
| 鉴权 | 是，管理员 JWT |

## 2. 请求参数（Query）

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

## 3. 响应结构

同 [goods-list.md](./goods-list.md) 的 `R<PageVO<GoodsListItemVO>>`（后台列表可包含非上架商品）。

## 4. 测试请求模板（curl）

```bash
curl -X GET "http://localhost:9203/inner/goods/page?pageNo=1&pageSize=10&status=0&source=1" ^
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN"
```
