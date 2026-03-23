# 内部 — 更新用户状态（管理员）

关联代码：[InnerUserAdminController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/inner/InnerUserAdminController.java)  
DTO：[UserStatusUpdateDTO.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/domain/admin/dto/UserStatusUpdateDTO.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `PUT` |
| 直连服务 URL | `PUT http://{host}:9202/inner/user/status` |
| Content-Type | `application/json` |
| 鉴权 | **管理员** JWT |

## 2. JSON Body

| 字段 | 类型 | 必填 | 说明 | 示例值 |
|------|------|------|------|--------|
| userId | string | 是 | 用户 id | `"5001"` |
| status | number | 是 | 0～1（禁用/启用等语义以服务为准） | `1` |

## 3. 响应结构

`R<Void>`；业务失败时可能 `R.fail()` 无细分码（以代码为准）。

## 4. 测试请求模板（curl）

```bash
curl -X PUT "http://localhost:9202/inner/user/status" ^
  -H "Authorization: Bearer ADMIN_OR_SYSTEM_FORWARDED_TOKEN" ^
  -H "Content-Type: application/json" ^
  -d "{\"userId\":5001,\"status\":1}"
```
