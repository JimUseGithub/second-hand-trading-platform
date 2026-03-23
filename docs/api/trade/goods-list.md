# 商品列表（公开，仅上架）

关联代码：[GoodsController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/goods/GoodsController.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `GET` |
| 网关完整 URL | `GET /api/friend/trade/goods/list` |
| 直连下游 URL | `GET http://{host}:9203/goods/list` |
| 鉴权 | 否（若走网关，需配置白名单方可未登录访问） |

## 2. 请求参数（Query）

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| pageNo | number | 否 | 页码，默认 1，最小 1 | `1` |
| pageSize | number | 否 | 每页条数，默认 20，最小 1 | `10` |
| categoryId | string | 否 | 按分类筛选 | `"1001"` |
| keyword | string | 否 | 标题模糊匹配 | `教材` |

## 3. 响应结构

`R<PageVO<GoodsListItemVO>>`

### data（PageVO）

| 字段 | 类型 | 说明 |
|------|------|------|
| total | number | 总记录数 |
| pages | number | 总页数 |
| list | array | 当前页商品列表 |

### data.list[]（GoodsListItemVO）

| 字段 | 类型 | 说明 |
|------|------|------|
| goodsId | string | 商品 id |
| categoryId | string | 分类 id |
| categoryName | string | 分类名称 |
| title | string | 标题 |
| conditionLevel | number | 成色等级 |
| price | number | 积分价 |
| tradeType | number | 1 当面交易 / 2 线下自提 |
| status | number | 此处均为上架 0 |
| source | number | 1 用户 / 2 官方 |
| coverImage | string | 封面图路径（sort 最小的一张） |
| createTime | string | 发布时间（ISO-8601 本地时间格式） |

## 4. 成功示例

```json
{
  "code": 1000,
  "msg": "操作成功",
  "data": {
    "total": 1,
    "pages": 1,
    "list": [
      {
        "goodsId": "20001",
        "categoryId": "1001",
        "categoryName": "教材教辅",
        "title": "高等数学教材九成新转让",
        "conditionLevel": 3,
        "price": 50,
        "tradeType": 1,
        "status": 0,
        "source": 1,
        "coverImage": "file/xxx/cover.jpg",
        "createTime": "2026-03-21T10:00:00"
      }
    ]
  }
}
```

## 5. 失败示例

```json
{
  "code": 3002,
  "msg": "页码不能小于1",
  "data": null
}
```

## 6. 测试请求模板（curl）

```bash
curl -X GET "http://localhost:18080/api/friend/trade/goods/list?pageNo=1&pageSize=10&categoryId=1001&keyword=教材"
```
