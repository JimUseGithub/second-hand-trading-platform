# 用户登录

关联代码：[UserController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/user/UserController.java)  
DTO：[UserLoginDTO.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/domain/user/dto/UserLoginDTO.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `POST` |
| 网关完整 URL | `POST /api/friend/user/user/login` |
| 直连服务 URL | `POST http://{host}:9202/user/login` |
| Content-Type | `application/json` |
| 鉴权 | 否 |

## 2. 请求参数（JSON Body）

| 字段 | 类型 | 必填 | 说明 | 示例值 |
|------|------|------|------|--------|
| account | string | 是 | 学号或邮箱 | `2022010001` |
| password | string | 是 | 密码 | `abc123` |

## 3. 响应结构

`R<UserLoginVO>`：成功时 `data` 含登录态（如 `token` 等，以实际 VO 为准）。

常见 `code`：`1000`；`3102` 用户不存在；`3103` 账号或密码错误；`3104` 黑名单；`2000` 服务繁忙。

## 4. 成功示例

```json
{
  "code": 1000,
  "msg": "操作成功",
  "data": {}
}
```

## 5. 测试请求模板（curl）

```bash
curl -X POST "http://localhost:18080/api/friend/user/user/login" ^
  -H "Content-Type: application/json" ^
  -d "{\"account\":\"2022010001\",\"password\":\"abc123\"}"
```
