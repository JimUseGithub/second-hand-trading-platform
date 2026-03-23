# 商品详情（公开，仅上架）

关联代码：[GoodsController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/goods/GoodsController.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `GET` |
| 网关完整 URL | `GET /api/friend/trade/goods/detail/{goodsId}` |
| 直连下游 URL | `GET http://{host}:9203/goods/detail/{goodsId}` |
| 鉴权 | 否 |

## 2. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|------|--------|
| goodsId | Path | number | 是 | 商品 id | `20001` |

## 3. 响应结构

`R<GoodsDetailVO>`

| 字段路径 | 类型 | 说明 |
|----------|------|------|
| data.goodsId | string | 商品 id |
| data.sellerId | string | 卖家用户 id |
| data.categoryId | string | 分类 id |
| data.categoryName | string | 分类名称 |
| data.title | string | 标题 |
| data.conditionLevel | number | 成色 |
| data.price | number | 积分价 |
| data.detail | string | 详情 |
| data.tradeType | number | 交易方式 |
| data.status | number | 0 上架 |
| data.source | number | 1 用户 / 2 官方 |
| data.createTime | string | 发布时间 |
| data.updateTime | string \| null | 更新时间 |
| data.images | array[string] | 图片路径，按 sort 升序 |

## 4. 成功示例

```json
{
  "code": 1000,
  "msg": "操作成功",
  "data": {
    "goodsId": "20001",
    "sellerId": "5001",
    "categoryId": "1001",
    "categoryName": "教材教辅",
    "title": "高等数学教材九成新转让",
    "conditionLevel": 3,
    "price": 50,
    "detail": "仅用过一学期，无笔记，校区面交。",
    "tradeType": 1,
    "status": 0,
    "source": 1,
    "createTime": "2026-03-21T10:00:00",
    "updateTime": null,
    "images": ["file/xxx/1.jpg", "file/xxx/2.jpg"]
  }
}
```

## 5. 失败示例

非上架或不存在（统一按不存在处理）：

```json
{
  "code": 3003,
  "msg": "资源不存在",
  "data": null
}
```

## 6. 测试请求模板（curl）

```bash
curl -X GET "http://localhost:18080/api/friend/trade/goods/detail/20001"
```
