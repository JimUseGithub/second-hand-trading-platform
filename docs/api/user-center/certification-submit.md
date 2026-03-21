# 提交实名认证

关联代码：[UserCertificationController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/certification/UserCertificationController.java)  
DTO：[UserCertificationSubmitDTO.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/domain/certification/dto/UserCertificationSubmitDTO.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `POST` |
| 网关完整 URL | `POST /api/friend/user/certification/submit` |
| 直连服务 URL | `POST http://{host}:9202/certification/submit` |
| Content-Type | `application/json` |
| 鉴权 | 是 |

## 2. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|------|--------|
| Authorization | Header | string | 是 | `Bearer {jwt}` | `Bearer ...` |

### JSON Body

| 字段 | 类型 | 必填 | 说明 | 示例值 |
|------|------|------|------|--------|
| studentId | string | 是 | 学号 | `2022010001` |
| name | string | 是 | 姓名 | `张三` |
| studentCardImg | string | 是 | 学生证图片路径（可先通过文件上传接口获得） | `file/ojtest/xxx.png` |

## 3. 响应结构

`R<Void>`，由 `BaseController.toR(certificationService.submit(...))` 转换业务结果。

## 4. 测试请求模板（curl）

```bash
curl -X POST "http://localhost:18080/api/friend/user/certification/submit" ^
  -H "Authorization: Bearer YOUR_USER_TOKEN" ^
  -H "Content-Type: application/json" ^
  -d "{\"studentId\":\"2022010001\",\"name\":\"张三\",\"studentCardImg\":\"file/ojtest/card.png\"}"
```
