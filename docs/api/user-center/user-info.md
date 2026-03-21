# 当前登录用户信息

关联代码：[UserController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/user/UserController.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `GET` |
| 网关完整 URL | `GET /api/friend/user/user/info` |
| 直连服务 URL | `GET http://{host}:9202/user/info` |
| Content-Type | 无 Body |
| 鉴权 | 是 |

## 2. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|------|--------|
| Authorization | Header | string | 是 | `Bearer {jwt}` | `Bearer ...` |

## 3. 响应结构

`R<LoginUserVO>`：字段以 VO 定义为准。

常见失败：`3001` 未授权；`2000` 服务繁忙。

## 4. 测试请求模板（curl）

```bash
curl -X GET "http://localhost:18080/api/friend/user/user/info" ^
  -H "Authorization: Bearer YOUR_USER_TOKEN"
```
