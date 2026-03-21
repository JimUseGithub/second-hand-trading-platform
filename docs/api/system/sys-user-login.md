# 管理端 — 管理员登录

关联代码：[SysUserController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/sysuser/SysUserController.java)  
DTO：[LoginDTO.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/domain/sysuser/dto/LoginDTO.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `POST` |
| 网关完整 URL | `POST /api/system/sys-user/login` |
| 直连 system URL | `POST http://{host}:9201/sys-user/login` |
| Content-Type | `application/json` |
| 鉴权 | 否 |

## 2. JSON Body

| 字段 | 类型 | 必填 | 说明 | 示例值 |
|------|------|------|------|--------|
| userAccount | string | 是 | 管理员账号 | `admin` |
| password | string | 是 | 密码 | `******` |

## 3. 响应结构

`R<LoginVO>`：含管理员登录 token 等（以 `LoginVO` 为准）。

常见业务码：`3102` 用户不存在；`3103` 用户名或密码错误；`2000` 服务繁忙。

## 4. 测试请求模板（curl）

```bash
curl -X POST "http://localhost:18080/api/system/sys-user/login" ^
  -H "Content-Type: application/json" ^
  -d "{\"userAccount\":\"admin\",\"password\":\"yourPassword\"}"
```
