# 批量排序分类（内部 / 管理员）

关联代码：[InnerGoodsCategoryController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/inner/InnerGoodsCategoryController.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `POST` |
| 下游 URL | `POST http://{host}:9203/inner/goods-category/sort` |
| Content-Type | `application/json` |
| 鉴权 | 是，管理员 JWT |

## 2. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|------|--------|
| Authorization | Header | string | 是 | `Bearer {管理员token}` | `Bearer ...` |
| items | Body | array | 是 | 排序项列表，不可为空 | 见下表 |

### items[] 元素

| 字段 | 类型 | 必填 | 说明 | 示例值 |
|------|------|------|------|--------|
| categoryId | string | 是 | 分类 id | `"1001"` |
| sort | number | 是 | 新排序值，越小越靠前 | `1` |

## 3. 响应结构

`R<Void>`

| code | 说明 |
|------|------|
| 1000 | 成功 |
| 3001 | 未授权 |
| 3002 | 参数校验失败 |
| 3003 | 某项 categoryId 不存在 |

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
  "code": 3002,
  "msg": "排序项不能为空",
  "data": null
}
```

## 6. 测试请求模板（curl）

```bash
curl -X POST "http://localhost:9203/inner/goods-category/sort" ^
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN" ^
  -H "Content-Type: application/json" ^
  -d "{\"items\":[{\"categoryId\":1001,\"sort\":1},{\"categoryId\":1002,\"sort\":2}]}"
```
