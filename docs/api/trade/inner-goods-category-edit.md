# 编辑分类（内部 / 管理员）

关联代码：[InnerGoodsCategoryController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/inner/InnerGoodsCategoryController.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `PUT` |
| 下游 URL | `PUT http://{host}:9203/inner/goods-category/edit` |
| Content-Type | `application/json` |
| 鉴权 | 是，管理员 JWT |

## 2. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|------|--------|
| Authorization | Header | string | 是 | `Bearer {管理员token}` | `Bearer ...` |
| categoryId | Body | number | 是 | 分类 id | `1001` |
| name | Body | string | 是 | 新名称，最多 4 字符 | `教辅` |
| sort | Body | number | 是 | 新排序值 | `2` |

## 3. 响应结构

`R<Void>`

| code | 说明 |
|------|------|
| 1000 | 成功 |
| 3001 | 未授权 |
| 3002 | 参数校验失败 |
| 3003 | 分类不存在 |
| 3004 | 名称与其他分类重复 |

## 4. 成功示例

```json
{
  "code": 1000,
  "msg": "操作成功",
  "data": null
}
```

## 5. 失败示例

```json
{
  "code": 3003,
  "msg": "资源不存在",
  "data": null
}
```

## 6. 测试请求模板（curl）

```bash
curl -X PUT "http://localhost:9203/inner/goods-category/edit" ^
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN" ^
  -H "Content-Type: application/json" ^
  -d "{\"categoryId\":1001,\"name\":\"教辅\",\"sort\":2}"
```
