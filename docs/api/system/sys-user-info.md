# 管理端 — 当前管理员信息

关联代码：[SysUserController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/sysuser/SysUserController.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `GET` |
| 网关完整 URL | `GET /api/system/sys-user/info` |
| 直连 system URL | `GET http://{host}:9201/sys-user/info` |
| Content-Type | 无 Body |
| 鉴权 | 是 |

## 2. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|------|--------|
| Authorization | Header | string | 是 | `Bearer {管理员jwt}` | `Bearer ...` |

## 3. 响应结构

`R<LoginUserVO>`（`sysUserService.info` 返回值，与通用 `LoginUserVO` 一致）。

## 4. 测试请求模板（curl）

```bash
curl -X GET "http://localhost:18080/api/system/sys-user/info" ^
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN"
```
