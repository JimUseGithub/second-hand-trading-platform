# 用户端接口文档（UserController）

关联代码：[UserController.java](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/user/UserController.java)

## 1. 基础信息

- 服务：UserCenterService（user-service）
- 网关前缀：`/api/friend/user/`
- 下游 Controller 前缀：`/user`
- 令牌请求头：`Authorization`
- 令牌前缀：`Bearer `

说明：
- 以下所有接口均以网关访问路径为准，即统一加上 `/api/friend/user/` 前缀。
- 路由推荐采用 `StripPrefix=3`（裁剪 `/api/friend/user` 三段），使下游服务实际收到的路径为 `/user/**`。

## 2. 通用返回结构

所有接口返回统一结构 `R<T>`：

```json
{
  "code": 1000,
  "msg": "操作成功",
  "data": {}
}
```

- `code=1000`：成功
- `code=2000`：服务繁忙请稍后重试
- `code=3002`：参数校验失败
- `code=3101`：用户已存在
- `code=3102`：用户不存在
- `code=3103`：账号或密码错误
- `code=3104`：您已被列入黑名单, 请联系管理员.

## 3. 用户注册

### 3.1 接口说明

- 请求方法：POST
- 请求路径：`/api/friend/user/user/register`
- Content-Type：`application/json`
- 鉴权：否

### 3.2 请求参数（JSON Body）

字段来源：[UserRegisterDTO.java](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/domain/user/dto/UserRegisterDTO.java)

| 字段 | 类型 | 必填 | 规则 |
|---|---|---:|---|
| studentId | string | 是 | 正则：`\\d{10}`（10位数字） |
| name | string | 是 | 正则：`[\\u4e00-\\u9fa5]{2,10}`（2-10个中文） |
| password | string | 是 | 正则：`^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{6,20}$`（6-20位，且必须同时包含字母+数字） |
| confirmPassword | string | 是 | 不为空，且必须与 password 完全一致（Controller 内额外校验） |
| email | string | 是 | 标准邮箱格式 |

### 3.3 请求示例

```bash
curl -X POST "http://localhost:18080/api/friend/user/user/register" ^
  -H "Content-Type: application/json" ^
  -d "{\"studentId\":\"2022010001\",\"name\":\"张三\",\"password\":\"abc123\",\"confirmPassword\":\"abc123\",\"email\":\"zhangsan@example.com\"}"
```

### 3.4 响应示例

成功（`R<Void>`，data 为 null）：

```json
{
  "code": 1000,
  "msg": "操作成功",
  "data": null
}
```

失败示例

- 两次密码不一致（Controller 内返回）：

```json
{
  "code": 3002,
  "msg": "两次输入的密码不一致",
  "data": null
}
```

- 学号/邮箱已存在：

```json
{
  "code": 3101,
  "msg": "用户已存在",
  "data": null
}
```

- 参数格式不合法（DTO 校验失败，示例：学号不是10位数字）：

```json
{
  "code": 3002,
  "msg": "学号格式不正确",
  "data": null
}
```

## 4. 用户登录

### 4.1 接口说明

- 请求方法：POST
- 请求路径：`/api/friend/user/user/login`
- Content-Type：`application/json`
- 鉴权：否

### 4.2 请求参数（JSON Body）

字段来源：[UserLoginDTO.java](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/domain/user/dto/UserLoginDTO.java)

| 字段 | 类型 | 必填 | 规则 |
|---|---|---:|---|
| account | string | 是 | 学号（10位数字）或邮箱 |
| password | string | 是 | 不为空 |

### 4.3 请求示例

```bash
curl -X POST "http://localhost:18080/api/friend/user/user/login" ^
  -H "Content-Type: application/json" ^
  -d "{\"account\":\"2022010001\",\"password\":\"abc123\"}"
```

### 4.4 响应示例

成功（返回 token）：

```json
{
  "code": 1000,
  "msg": "操作成功",
  "data": {
    "token": "eyJhbGciOiJIUzUxMiJ9.xxx.yyy"
  }
}
```

失败示例

- 用户不存在：

```json
{
  "code": 3102,
  "msg": "用户不存在",
  "data": null
}
```

- 账号或密码错误：

```json
{
  "code": 3103,
  "msg": "账号或密码错误",
  "data": null
}
```

- 用户已被禁用：

```json
{
  "code": 3104,
  "msg": "您已被列入黑名单, 请联系管理员.",
  "data": null
}
```

## 5. 用户退出登录

### 5.1 接口说明

- 请求方法：DELETE
- 请求路径：`/api/friend/user/user/logout`
- 鉴权：是（需要携带登录 token）

### 5.2 请求头

| Header | 必填 | 示例 |
|---|---:|---|
| Authorization | 是 | `Bearer eyJhbGciOiJIUzUxMiJ9.xxx.yyy` |

### 5.3 请求示例

```bash
curl -X DELETE "http://localhost:18080/api/friend/user/user/logout" ^
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9.xxx.yyy"
```

### 5.4 响应示例

成功：

```json
{
  "code": 1000,
  "msg": "操作成功",
  "data": null
}
```

