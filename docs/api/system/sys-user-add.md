# 管理端 — 新增管理员（开发/运维）

关联代码：[SysUserController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/sysuser/SysUserController.java)  
DTO：[SysUserAddDTO.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/domain/sysuser/dto/SysUserAddDTO.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `POST` |
| 网关完整 URL | `POST /api/system/sys-user/add` |
| 直连 system URL | `POST http://{host}:9201/sys-user/add` |
| Content-Type | `application/json` |
| 鉴权 | 否（注释为开发测试接口；生产环境建议加固） |

## 2. JSON Body

| 字段 | 类型 | 必填 | 说明 | 示例值 |
|------|------|------|------|--------|
| userAccount | string | 否 | 账号 | `newadmin` |
| password | string | 否 | 密码 | `******` |
| nickName | string | 否 | 昵称 | `测试管理员` |

> 字段校验以 DTO/服务层为准；未标 `@NotNull` 的字段在 Java 侧可能允许为空，请以实际校验为准。

## 3. 响应结构

`R<Void>`。`3101` 用户已存在等见全局错误码。

## 4. 测试请求模板（curl）

```bash
curl -X POST "http://localhost:18080/api/system/sys-user/add" ^
  -H "Content-Type: application/json" ^
  -d "{\"userAccount\":\"newadmin\",\"password\":\"pass123\",\"nickName\":\"测试\"}"
```
