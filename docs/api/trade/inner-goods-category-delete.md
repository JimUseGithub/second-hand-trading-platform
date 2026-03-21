# 删除分类（内部 / 管理员）

关联代码：[InnerGoodsCategoryController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/inner/InnerGoodsCategoryController.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `DELETE` |
| 下游 URL | `DELETE http://{host}:9203/inner/goods-category/delete?categoryId={id}` |
| 鉴权 | 是，管理员 JWT |

## 2. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|------|--------|
| Authorization | Header | string | 是 | `Bearer {管理员token}` | `Bearer ...` |
| categoryId | Query | number | 是 | 要删除的分类 id | `1001` |

## 3. 业务规则

若该分类下仍存在 **上架（status=0）** 或 **已下单（status=2）** 的商品，则 **禁止删除**。

## 4. 响应结构

`R<Void>`

| code | 说明 |
|------|------|
| 1000 | 成功 |
| 3001 | 未授权 |
| 3003 | 分类不存在 |
| 3201 | 分类下存在上架或已下单商品，无法删除 |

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
  "code": 3201,
  "msg": "该分类下存在上架或已下单商品，无法删除",
  "data": null
}
```

## 7. 测试请求模板（curl）

```bash
curl -X DELETE "http://localhost:9203/inner/goods-category/delete?categoryId=1001" ^
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN"
```
