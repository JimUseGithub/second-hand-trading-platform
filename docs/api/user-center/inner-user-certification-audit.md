# 内部 — 审核实名认证（管理员）

关联代码：[InnerUserAdminController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/inner/InnerUserAdminController.java)  
DTO：[UserCertificationAuditDTO.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/domain/admin/dto/UserCertificationAuditDTO.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `PUT` |
| 直连服务 URL | `PUT http://{host}:9202/inner/user/certification/audit` |
| Content-Type | `application/json` |
| 鉴权 | **管理员** JWT |

## 2. JSON Body

| 字段 | 类型 | 必填 | 说明 | 示例值 |
|------|------|------|------|--------|
| userId | string | 是 | 用户 id | `"5001"` |
| auditStatus | number | 是 | 1～2（通过/驳回等，以服务实现为准） | `1` |
| auditReason | string | 否 | 驳回原因等 | `照片不清晰` |

## 3. 响应结构

`R<Void>`。

## 4. 测试请求模板（curl）

```bash
curl -X PUT "http://localhost:9202/inner/user/certification/audit" ^
  -H "Authorization: Bearer ADMIN_OR_SYSTEM_FORWARDED_TOKEN" ^
  -H "Content-Type: application/json" ^
  -d "{\"userId\":5001,\"auditStatus\":1}"
```
