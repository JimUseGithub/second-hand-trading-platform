# 内部 — 用户分页列表（管理员）

关联代码：[InnerUserAdminController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/inner/InnerUserAdminController.java)  
Query：[UserAdminQueryDTO.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/domain/admin/dto/UserAdminQueryDTO.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `GET` |
| 直连服务 URL | `GET http://{host}:9202/inner/user/page` |
| 鉴权 | **管理员** JWT |

## 2. 业务说明

`assertAdmin`：从上下文读取登录用户，要求身份为管理员。

## 3. 请求参数（Query）

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|--------|
| Authorization | Header | 是 | `Bearer {管理员jwt}` | `Bearer ...` |
| pageNum | number | 否 | 页码，默认 1 | `1` |
| pageSize | number | 否 | 每页条数，默认 10，最大 200 | `10` |
| studentId | string | 否 | 学号模糊/精确条件（以服务实现为准） | `2022` |
| name | string | 否 | 姓名 | `张` |
| status | number | 否 | 用户状态筛选 | `0` |

## 4. 响应结构

`R<PageVO<UserAdminListVO>>`（分页结构见 [trade/README.md §1.2](../trade/README.md#12-分页结构-pagevot)）。

## 5. 测试请求模板（curl）

```bash
curl -X GET "http://localhost:9202/inner/user/page?pageNum=1&pageSize=10" ^
  -H "Authorization: Bearer ADMIN_OR_SYSTEM_FORWARDED_TOKEN"
```
