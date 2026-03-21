# 管理端 — 管理员退出登录

关联代码：[SysUserController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/sysuser/SysUserController.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `DELETE` |
| 网关完整 URL | `DELETE /api/system/sys-user/logout` |
| 直连 system URL | `DELETE http://{host}:9201/sys-user/logout` |
| Content-Type | 无 Body |
| 鉴权 | 是 |

## 2. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|------|--------|
| Authorization | Header | string | 是 | `Bearer {管理员jwt}` | `Bearer ...` |

## 3. 响应结构

`R<Void>`：删除 Redis 登录态。

## 4. 测试请求模板（curl）

```bash
curl -X DELETE "http://localhost:18080/api/system/sys-user/logout" ^
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN"
```
