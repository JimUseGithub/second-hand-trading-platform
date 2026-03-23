# 发布商品（C 端）

关联代码：[GoodsController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/goods/GoodsController.java)  
DTO：[GoodsPublishDTO.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/domain/goods/dto/GoodsPublishDTO.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `POST` |
| 网关完整 URL | `POST /api/friend/trade/goods/publish` |
| Content-Type | `application/json` |
| 鉴权 | 是，普通用户 JWT |
| 前置条件 | 服务端会调用 user-service **实名认证校验**（需同一 `Authorization`） |

## 2. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|------|--------|
| Authorization | Header | string | 是 | `Bearer {用户token}` | `Bearer ...` |

### JSON Body

| 字段 | 类型 | 必填 | 说明 | 示例值 |
|------|------|------|------|--------|
| categoryId | string | 是 | 分类 id（须存在） | `"1001"` |
| title | string | 是 | 标题，10～30 字符 | `高等数学教材九成新转让包邮` |
| conditionLevel | number | 是 | 成色等级，1～10 | `3` |
| price | number | 是 | 积分价格，≥1 | `50` |
| detail | string | 是 | 详情，20～200 字符 | `仅用过一学期，无笔记，校区图书馆门口面交。` |
| tradeType | number | 是 | 1 当面交易 / 2 线下自提 | `1` |
| images | array[string] | 是 | 1～5 张图片路径（建议先走文件上传接口） | `["file/xxx/1.jpg"]` |

## 3. 响应结构

`R<Void>`，成功 `code=1000`。

## 4. 成功示例

```json
{
  "code": 1000,
  "msg": "操作成功",
  "data": null
}
```

## 5. 失败示例

未实名或校验不通过（常见 3002）：

```json
{
  "code": 3002,
  "msg": "参数校验失败",
  "data": null
}
```

参数长度不符：

```json
{
  "code": 3002,
  "msg": "标题长度为10-30个字符",
  "data": null
}
```

## 6. 测试请求模板（curl）

```bash
curl -X POST "http://localhost:18080/api/friend/trade/goods/publish" ^
  -H "Authorization: Bearer YOUR_USER_TOKEN" ^
  -H "Content-Type: application/json" ^
  -d "{\"categoryId\":1001,\"title\":\"高等数学教材九成新转让包邮包邮\",\"conditionLevel\":3,\"price\":50,\"detail\":\"仅用过一学期，无笔记，校区图书馆门口面交。详情补充到二十字以上。\",\"tradeType\":1,\"images\":[\"file/demo/1.jpg\"]}"
```

> 注意：`title` 需满足 10～30 字符；`detail` 需 20～200 字符（按后端校验）。
