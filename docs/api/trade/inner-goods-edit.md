# 编辑商品（内部 / 管理员）

关联代码：[InnerGoodsController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/inner/InnerGoodsController.java)  
DTO：[InnerGoodsEditDTO.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/domain/goods/dto/InnerGoodsEditDTO.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `PUT` |
| 下游 URL | `PUT http://{host}:9203/inner/goods/edit` |
| Content-Type | `application/json` |
| 鉴权 | 是，管理员 JWT |

## 2. JSON Body 字段

| 字段 | 类型 | 必填 | 说明 | 示例值 |
|------|------|------|------|--------|
| goodsId | string | 是 | 商品 id | `"20001"` |
| categoryId | string | 是 | 分类 id | `"1001"` |
| title | string | 是 | 10～30 字符 | `官方活动标题更新样例文案` |
| conditionLevel | number | 是 | 1～10 | `5` |
| price | number | 是 | ≥1 | `2` |
| detail | string | 是 | 20～200 字符 | `更新后的详情说明，需满足二十字以上。` |
| tradeType | number | 是 | 1 或 2 | `1` |
| images | array[string] | 是 | 1～5 张 | `["file/official/1.jpg"]` |
| source | number | 是 | 1 或 2 | `2` |
| sellerId | string | 条件 | source=1 时必填 | `"5001"` |

## 3. 业务规则

- **已下单（status=2）** 不可编辑。
- `source=2` 时 `sellerId` 忽略，使用配置的官方卖家 id。

## 4. 响应结构

`R<Void>`，失败常见 `3003`、`3202`、`3002`。

## 5. 测试请求模板（curl）

```bash
curl -X PUT "http://localhost:9203/inner/goods/edit" ^
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN" ^
  -H "Content-Type: application/json" ^
  -d "{\"goodsId\":20001,\"categoryId\":1001,\"title\":\"官方活动标题更新样例文案\",\"conditionLevel\":5,\"price\":2,\"detail\":\"更新后的详情说明，需满足二十字以上。\",\"tradeType\":1,\"images\":[\"file/official/1.jpg\"],\"source\":2}"
```
