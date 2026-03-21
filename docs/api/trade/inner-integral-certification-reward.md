# 实名认证通过赠送积分（内部）

关联代码：[InnerIntegralController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/inner/InnerIntegralController.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `POST` |
| 下游 URL | `POST http://{host}:9203/inner/integral/certification/reward?userId={userId}` |
| 鉴权 | **无**（内部服务间调用；生产环境建议通过网络隔离或网关限制仅内网访问） |
| 调用方 | 典型为 **user-service**（实名审核通过后） |

## 2. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|------|--------|
| userId | Query | number | 是 | 获得积分的用户 id | `5001` |

无 Body。

## 3. 响应结构

`R<Void>`

| code | 说明 |
|------|------|
| 1000 | 成功（含已赠送过则幂等成功） |
| 3000 | 操作失败等业务失败 |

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
  "code": 3000,
  "msg": "操作失败",
  "data": null
}
```

## 6. 测试请求模板（curl）

```bash
curl -X POST "http://localhost:9203/inner/integral/certification/reward?userId=5001"
```
