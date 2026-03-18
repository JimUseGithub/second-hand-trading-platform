# 文件上传 API 文档介绍

关联代码：
- [FileController.java](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/file/FileController.java)
- [FileServiceImpl.java](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/service/file/impl/FileServiceImpl.java)
- [OSSService.java](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-common/second-hand-trading-platform-common-file/src/main/java/com/zxj/common/file/service/OSSService.java)
- [OSSResult.java](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-common/second-hand-trading-platform-common-file/src/main/java/com/zxj/common/file/domain/OSSResult.java)

## 1. 基础信息

- 服务：UserCenterService（user-service）
- 网关前缀：`/api/friend/user/`
- 下游 Controller 前缀：`/file`
- 令牌请求头：`Authorization`
- 令牌前缀：`Bearer `

说明：
- 以下接口均以网关访问路径为准，即统一加上 `/api/friend/user/` 前缀。
- 路由推荐采用 `StripPrefix=3`（裁剪 `/api/friend/user` 三段），使下游服务实际收到的路径为 `/file/**`。

## 2. 通用返回结构

所有接口返回统一结构 `R<T>`：

```json
{
  "code": 1000,
  "msg": "操作成功",
  "data": {}
}
```

- `code=1000`：成功
- `code=2000`：服务繁忙请稍后重试
- `code=3001`：未授权
- `code=3401`：文件上传失败
- `code=3402`：当天上传图片数量超过上限

## 3. 上传文件

### 3.1 接口说明

- 请求方法：POST
- 请求路径：`/api/friend/user/file/upload`
- 鉴权：是（需要携带登录 token）
- Content-Type：`multipart/form-data`

### 3.2 请求头

| Header | 必填 | 示例 |
|---|---:|---|
| Authorization | 是 | `Bearer eyJhbGciOiJIUzUxMiJ9.xxx.yyy` |

### 3.3 请求参数（FormData）

| 字段 | 类型 | 必填 | 说明 |
|---|---|---:|---|
| file | file | 是 | 要上传的文件 |

### 3.4 请求示例

```bash
curl -X POST "http://localhost:18080/api/friend/user/file/upload" ^
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9.xxx.yyy" ^
  -F "file=@C:\\path\\to\\image.png"
```

### 3.5 响应数据（data 字段）

响应类型：`R<OSSResult>`

| 字段 | 类型 | 说明 |
|---|---|---|
| name | string | 文件唯一标识（上传成功时返回） |
| success | boolean | true 成功 / false 失败 |

### 3.6 响应示例

成功：

```json
{
  "code": 1000,
  "msg": "操作成功",
  "data": {
    "name": "file/ojtest/656f6f4a5b1146b2b9e6b37f0c2c9b8a.png",
    "success": true
  }
}
```

失败示例

- 文件上传失败：

```json
{
  "code": 3401,
  "msg": "文件上传失败",
  "data": null
}
```

- 当天上传图片数量超过上限：

```json
{
  "code": 3402,
  "msg": "当天上传图片数量超过上限",
  "data": null
}
```

