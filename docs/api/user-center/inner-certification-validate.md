# 内部 — 校验用户状态与实名（供 trade 等）

关联代码：[InnerCertificationController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/inner/InnerCertificationController.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `GET` |
| 网关完整 URL | 一般 **不暴露**；服务间直连 |
| 直连服务 URL | `GET http://{host}:9202/inner/certification/validate` |
| Content-Type | 无 Body |
| 鉴权 | 是（携带用户 JWT，trade 在发布/上架等场景转发） |

## 2. 业务说明

`certificationService.validateUserStatusAndCertified(token)`：校验用户状态 + 是否已通过实名，供 trade 发布商品等前置调用。  
未通过时由全局异常处理返回 **`R`**（HTTP 仍为 200）：**3105**「未实名」、**3106**「实名审核失败」；成功时 **1000** 且 `data` 为空。

## 3. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|------|--------|
| Authorization | Header | string | 是 | `Bearer {用户jwt}` | `Bearer ...` |

## 4. 响应结构

`R<Void>`：成功 `code=1000`；失败为业务码（如 **3105**、**3106**）及对应 `msg`（由 trade 侧 Feign 消费后映射为对 C 端统一文案 **3107**）。

## 5. 测试请求模板（curl）

```bash
curl -X GET "http://localhost:9202/inner/certification/validate" ^
  -H "Authorization: Bearer USER_JWT_FROM_TRADE_FORWARD"
```
