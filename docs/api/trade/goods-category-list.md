# 分类列表（C 端）

关联代码：[GoodsCategoryController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/category/GoodsCategoryController.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `GET` |
| 网关完整 URL | `GET /api/friend/trade/goods-category/list` |
| 直连 trade 下游 URL | `GET http://{host}:9203/goods-category/list` |
| Content-Type | 无 Body |
| 鉴权 | 否（建议在网关白名单放行，便于未登录浏览） |

## 2. 请求参数

无 Query / Body。

| 参数名 | 位置 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|------|--------|
| （无） | — | — | — | — | — |

## 3. 响应结构

统一包装 `R<List<GoodsCategoryVO>>`。

| 字段路径 | 类型 | 说明 |
|----------|------|------|
| code | number | 业务状态码，成功为 1000 |
| msg | string | 提示信息 |
| data | array \| null | 分类列表 |
| data[].categoryId | string | 分类主键 |
| data[].name | string | 分类名称 |
| data[].sort | number | 排序值，越小越靠前 |

## 4. 成功示例

```json
{
  "code": 1000,
  "msg": "操作成功",
  "data": [
    { "categoryId": "1001", "name": "教材教辅", "sort": 1 },
    { "categoryId": "1002", "name": "数码3C", "sort": 2 }
  ]
}
```

## 5. 失败示例

```json
{
  "code": 2000,
  "msg": "服务繁忙请稍后重试",
  "data": null
}
```

## 6. 测试请求模板（curl）

```bash
curl -X GET "http://localhost:18080/api/friend/trade/goods-category/list"
```

直连：

```bash
curl -X GET "http://localhost:9203/goods-category/list"
```
