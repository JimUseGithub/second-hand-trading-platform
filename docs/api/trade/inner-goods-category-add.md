# 新增分类（内部 / 管理员）

关联代码：[InnerGoodsCategoryController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/inner/InnerGoodsCategoryController.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `POST` |
| 下游 URL | `POST http://{host}:9203/inner/goods-category/add` |
| Content-Type | `application/json` |
| 鉴权 | 是，管理员 JWT |

## 2. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|------|--------|
| Authorization | Header | string | 是 | `Bearer {管理员token}` | `Bearer ...` |
| name | Body | string | 是 | 分类名称，最多 4 个字符 | `文具` |
| sort | Body | number | 否 | 排序，越小越靠前；不传默认 0 | `10` |

### JSON Body 字段

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| name | string | 是 | 最长 4 字符 |
| sort | number | 否 | 整数 |

## 3. 响应结构

`R<Void>`：`data` 多为 `null`。

| code | 说明 |
|------|------|
| 1000 | 成功 |
| 3001 | 未授权 |
| 3002 | 参数校验失败 |
| 3004 | 名称已存在（资源已存在） |

## 4. 成功示例

```json
{
  "code": 1000,
  "msg": "操作成功",
  "data": null
}
```

## 5. 失败示例

名称重复：

```json
{
  "code": 3004,
  "msg": "资源已存在",
  "data": null
}
```

## 6. 测试请求模板（curl）

```bash
curl -X POST "http://localhost:9203/inner/goods-category/add" ^
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN" ^
  -H "Content-Type: application/json" ^
  -d "{\"name\":\"文具\",\"sort\":10}"
```
