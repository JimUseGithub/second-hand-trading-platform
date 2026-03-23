# 编辑自己的商品

关联代码：[GoodsController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/goods/GoodsController.java)  
DTO：[GoodsEditDTO.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/domain/goods/dto/GoodsEditDTO.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `PUT` |
| 网关完整 URL | `PUT /api/friend/trade/goods/edit` |
| Content-Type | `application/json` |
| 鉴权 | 是，普通用户 JWT |

## 2. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 |
|--------|------|------|------|------|
| Authorization | Header | string | 是 | `Bearer {用户token}` |

### JSON Body

| 字段 | 类型 | 必填 | 说明 | 示例值 |
|------|------|------|------|--------|
| goodsId | string | 是 | 要编辑的商品 id | `"20001"` |
| categoryId | string | 是 | 分类 id | `"1001"` |
| title | string | 是 | 10～30 字符 | `高等数学教材九成新转让包邮` |
| conditionLevel | number | 是 | 1～10 | `3` |
| price | number | 是 | ≥1 | `45` |
| detail | string | 是 | 20～200 字符 | `降价出，仅用过一学期……（补足长度）` |
| tradeType | number | 是 | 1 或 2 | `1` |
| images | array[string] | 是 | 1～5 张 | `["file/xxx/1.jpg"]` |

## 3. 业务规则

- 仅 **本人** 商品可编辑。
- **已下单（status=2）** 不可编辑。
- 会再次校验 **实名认证**（与发布相同逻辑）。

## 4. 响应结构

`R<Void>`

| code | 说明 |
|------|------|
| 1000 | 成功 |
| 3001 | 未授权 / 非本人 |
| 3002 | 参数或认证校验失败 |
| 3003 | 商品不存在 |
| 3202 | 状态不允许 |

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
curl -X PUT "http://localhost:18080/api/friend/trade/goods/edit" ^
  -H "Authorization: Bearer YOUR_USER_TOKEN" ^
  -H "Content-Type: application/json" ^
  -d "{\"goodsId\":20001,\"categoryId\":1001,\"title\":\"高等数学教材九成新转让包邮包邮\",\"conditionLevel\":3,\"price\":45,\"detail\":\"降价出，仅用过一学期无笔记，校区面交。补充文字到二十字以上。\",\"tradeType\":1,\"images\":[\"file/demo/1.jpg\"]}"
```
