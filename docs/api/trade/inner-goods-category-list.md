# 分类列表（内部 / 管理员）

关联代码：[InnerGoodsCategoryController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/inner/InnerGoodsCategoryController.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `GET` |
| 下游 URL | `GET http://{host}:9203/inner/goods-category/list` |
| 鉴权 | 是，**管理员** JWT |

## 2. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|------|--------|
| Authorization | Header | string | 是 | `Bearer {管理员token}` | `Bearer eyJhbGciOiJIUzUxMiJ9...` |

## 3. 响应结构

同 [goods-category-list.md](./goods-category-list.md) 的 `data` 元素结构，`R<List<{categoryId,name,sort}>>`。

## 4. 成功示例

```json
{
  "code": 1000,
  "msg": "操作成功",
  "data": [
    { "categoryId": "1001", "name": "教材教辅", "sort": 1 }
  ]
}
```

## 5. 失败示例

未授权（非管理员或 token 无效）：

```json
{
  "code": 3001,
  "msg": "未授权",
  "data": null
}
```

## 6. 测试请求模板（curl）

```bash
curl -X GET "http://localhost:9203/inner/goods-category/list" ^
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN"
```
