# 新增商品（内部 / 管理员）

关联代码：[InnerGoodsController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/inner/InnerGoodsController.java)  
DTO：[InnerGoodsAddDTO.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/domain/goods/dto/InnerGoodsAddDTO.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `POST` |
| 下游 URL | `POST http://{host}:9203/inner/goods/add` |
| Content-Type | `application/json` |
| 鉴权 | 是，管理员 JWT |

## 2. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 |
|--------|------|------|------|------|
| Authorization | Header | string | 是 | `Bearer {管理员token}` |

### JSON Body

| 字段 | 类型 | 必填 | 说明 | 示例值 |
|------|------|------|------|--------|
| categoryId | string | 是 | 分类 id | `"1001"` |
| title | string | 是 | 10～30 字符 | `官方二手书回收活动说明` |
| conditionLevel | number | 是 | 1～10 | `5` |
| price | number | 是 | 积分价格，须 ≥1 | `1` |
| detail | string | 是 | 20～200 字符 | `平台官方活动说明文案，请补充到二十字以上满足校验。` |
| tradeType | number | 是 | 1 或 2 | `1` |
| images | array[string] | 是 | 1～5 张 | `["file/official/1.jpg"]` |
| source | number | 是 | 1 普通（须 sellerId）/ 2 官方 | `2` |
| sellerId | string | 条件 | **source=1 时必填**，指定卖家 `tb_user.user_id` | `"5001"` |
| status | number | 否 | 0 上架 / 1 下架，默认 0 | `0` |

### 官方活动（source=2）

- `sellerId` **忽略**，实际写入 `tb_goods.seller_id = zxj.official.seller-user-id`（trade 配置，默认 `1`）。

## 3. 响应结构

`R<Void>`

## 4. 成功示例

```json
{
  "code": 1000,
  "msg": "操作成功",
  "data": null
}
```

## 5. 失败示例

`source=1` 但未传 `sellerId`：

```json
{
  "code": 3002,
  "msg": "参数校验失败",
  "data": null
}
```

## 6. 测试请求模板（curl）

官方活动：

```bash
curl -X POST "http://localhost:9203/inner/goods/add" ^
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN" ^
  -H "Content-Type: application/json" ^
  -d "{\"categoryId\":1001,\"title\":\"官方二手书回收活动说明文案\",\"conditionLevel\":5,\"price\":1,\"detail\":\"平台官方活动说明文案，请补充到二十字以上满足校验要求。\",\"tradeType\":1,\"images\":[\"file/official/1.jpg\"],\"source\":2,\"status\":0}"
```

代用户发布（source=1）：

```bash
curl -X POST "http://localhost:9203/inner/goods/add" ^
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN" ^
  -H "Content-Type: application/json" ^
  -d "{\"categoryId\":1001,\"title\":\"代用户发布商品标题样例文案\",\"conditionLevel\":3,\"price\":10,\"detail\":\"管理员代发测试商品详情文字需满足二十字以上长度要求。\",\"tradeType\":1,\"images\":[\"file/x/1.jpg\"],\"source\":1,\"sellerId\":5001,\"status\":0}"
```
