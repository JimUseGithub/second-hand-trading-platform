# 用户注册

关联代码：[UserController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/user/UserController.java)  
DTO：[UserRegisterDTO.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/domain/user/dto/UserRegisterDTO.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `POST` |
| 网关完整 URL | `POST /api/friend/user/user/register` |
| 直连服务 URL | `POST http://{host}:9202/user/register` |
| Content-Type | `application/json` |
| 鉴权 | 否 |

## 2. 业务说明

- Controller 内校验：`password` 与 `confirmPassword` 必须一致，否则返回失败（非标准参数校验码文案）。
- 注册逻辑由 `IUserService.register` 完成；用户已存在等见响应 `code`。

## 3. 请求参数（JSON Body）

| 字段 | 类型 | 必填 | 说明 | 示例值 |
|------|------|------|------|--------|
| studentId | string | 是 | 学号 | `2022010001` |
| name | string | 是 | 姓名 | `张三` |
| password | string | 是 | 密码 | `abc123` |
| confirmPassword | string | 是 | 确认密码，须与 password 一致 | `abc123` |
| email | string | 是 | 邮箱（格式校验） | `zhangsan@example.com` |

## 4. 响应结构

`R<Void>`：成功时 `data` 为 `null`。

常见 `code`：`1000` 成功；`2000` 服务繁忙；`3002` 参数校验失败；`3101` 用户已存在。

## 5. 成功示例

```json
{
  "code": 1000,
  "msg": "操作成功",
  "data": null
}
```

## 6. 测试请求模板（curl）

```bash
curl -X POST "http://localhost:18080/api/friend/user/user/register" ^
  -H "Content-Type: application/json" ^
  -d "{\"studentId\":\"2022010001\",\"name\":\"张三\",\"password\":\"abc123\",\"confirmPassword\":\"abc123\",\"email\":\"zhangsan@example.com\"}"
```
