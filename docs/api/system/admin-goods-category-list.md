# 管理端 — 分类列表

关联代码：[AdminGoodsCategoryController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminGoodsCategoryController.java)  
下游实现（trade）：[inner-goods-category-list.md](../trade/inner-goods-category-list.md)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `GET` |
| **网关完整 URL** | `GET /api/system/goods-category/list` |
| **直连 system URL**（无网关） | `GET http://{host}:9201/goods-category/list` |
| Content-Type | 无 Body |
| 鉴权 | **管理员** JWT |

## 2. 转发说明

system 将请求转发至：`GET {trade-base}/inner/goods-category/list`，并透传请求头 `Authorization`。

## 3. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|------|--------|
| Authorization | Header | string | 是 | `Bearer {管理员token}` | `Bearer eyJhbGciOiJIUzUxMiJ9...` |

## 4. 响应结构

`R<List<{ categoryId, name, sort }>>`，与 trade 内部接口一致。字段说明见 [inner-goods-category-list.md](../trade/inner-goods-category-list.md)。

## 5. 成功示例

```json
{
  "code": 1000,
  "msg": "操作成功",
  "data": [
    { "categoryId": "1001", "name": "教材教辅", "sort": 1 }
  ]
}
```

## 6. 失败示例

```json
{
  "code": 3001,
  "msg": "未授权",
  "data": null
}
```

trade 不可达时可能返回 `2000` 或连接失败（取决于异常处理）。

## 7. 测试请求模板（curl）

经网关（端口 18080 示例）：

```bash
curl -X GET "http://localhost:18080/api/system/goods-category/list" ^
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN"
```

直连 system：

```bash
curl -X GET "http://localhost:9201/goods-category/list" ^
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN"
```
