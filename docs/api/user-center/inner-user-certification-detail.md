# 内部 — 用户实名认证详情（管理员）

关联代码：[InnerUserAdminController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/inner/InnerUserAdminController.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `GET` |
| 直连服务 URL | `GET http://{host}:9202/inner/user/certification/{userId}` |
| 鉴权 | **管理员** JWT |

## 2. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|------|--------|
| Authorization | Header | string | 是 | `Bearer {管理员jwt}` | `Bearer ...` |
| userId | Path | number | 是 | 用户 id | `5001` |

## 3. 响应结构

`R<UserCertificationVO>`。

## 4. 测试请求模板（curl）

```bash
curl -X GET "http://localhost:9202/inner/user/certification/5001" ^
  -H "Authorization: Bearer ADMIN_OR_SYSTEM_FORWARDED_TOKEN"
```
