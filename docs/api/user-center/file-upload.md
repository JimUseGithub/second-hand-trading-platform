# 上传文件

关联代码：[FileController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/file/FileController.java)  
返回类型：[OSSResult.java](../../../second-hand-trading-platform-common/second-hand-trading-platform-common-file/src/main/java/com/zxj/common/file/domain/OSSResult.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `POST` |
| 网关完整 URL | `POST /api/friend/user/file/upload` |
| 直连服务 URL | `POST http://{host}:9202/file/upload` |
| Content-Type | `multipart/form-data`（推荐；与 Spring 常见写法一致） |
| 鉴权 | 是（`Authorization`） |

> 说明：若运行时代码与 `multipart` 参数绑定不一致，以实际联调为准；本文档按 **表单字段名 `file`** 描述约定。

## 2. 请求参数

| 参数名 | 位置 | 类型 | 必填 | 说明 | 示例值 |
|--------|------|------|------|------|--------|
| Authorization | Header | string | 是 | `Bearer {jwt}` | `Bearer ...` |
| file | FormData | file | 是 | 上传文件 | （二进制） |

## 3. 响应结构

`R<OSSResult>`：

| 字段路径 | 类型 | 说明 |
|----------|------|------|
| data.name | string | **完整图片 URL**（`file.oss.downloadUrl` + OSS 对象 key），可直接写入头像、商品图等字段 |
| data.url | string | 与 `name` 相同，任选其一 |
| data.success | boolean | 是否成功 |

常见错误码：`3401` 上传失败；`3402` 当日数量超限；`3001` 未授权（以 `ResultCode` 为准）。

## 4. 成功示例

```json
{
  "code": 1000,
  "msg": "操作成功",
  "data": {
    "name": "https://example-bucket.oss-cn-beijing.aliyuncs.com/second_hand_trade/656f6f4a5b1146b2b9e6b37f0c2c9b8a.png",
    "url": "https://example-bucket.oss-cn-beijing.aliyuncs.com/second_hand_trade/656f6f4a5b1146b2b9e6b37f0c2c9b8a.png",
    "success": true
  }
}
```

## 5. 测试请求模板（curl）

```bash
curl -X POST "http://localhost:18080/api/friend/user/file/upload" ^
  -H "Authorization: Bearer YOUR_USER_TOKEN" ^
  -F "file=@C:\\path\\to\\image.png"
```
