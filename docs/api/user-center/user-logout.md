# 用户退出登录

关联代码：[UserController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/user/UserController.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `DELETE` |
| 网关完整 URL | `DELETE /api/friend/user/user/logout` |
| 直连服务 URL | `DELETE http://{host}:9202/user/logout` |
| Content-Type | 无 Body |
| 鉴权 | 是（`Authorization`） |

## 2. 业务说明

依据 token 删除 Redis 登录缓存，由 `IUserService.logout` 实现。

## 3. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|------|--------|
| Authorization | Header | string | 是 | `Bearer {jwt}` | `Bearer ...` |

## 4. 响应结构

`R<Void>`。

## 5. 测试请求模板（curl）

```bash
curl -X DELETE "http://localhost:18080/api/friend/user/user/logout" ^
  -H "Authorization: Bearer YOUR_USER_TOKEN"
```
