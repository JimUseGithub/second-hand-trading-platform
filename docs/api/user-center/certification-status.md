# 查询实名认证状态

关联代码：[UserCertificationController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/certification/UserCertificationController.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `GET` |
| 网关完整 URL | `GET /api/friend/user/certification/status` |
| 直连服务 URL | `GET http://{host}:9202/certification/status` |
| Content-Type | 无 Body |
| 鉴权 | 是 |

## 2. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|------|--------|
| Authorization | Header | string | 是 | `Bearer {jwt}` | `Bearer ...` |

## 3. 响应结构

`R<UserCertificationStatusVO>`：具体字段见 VO 定义。

## 4. 测试请求模板（curl）

```bash
curl -X GET "http://localhost:18080/api/friend/user/certification/status" ^
  -H "Authorization: Bearer YOUR_USER_TOKEN"
```
