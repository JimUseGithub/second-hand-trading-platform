# 积分流水（C 端）

关联代码：[IntegralController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/integral/IntegralController.java)

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `GET` |
| 网关完整 URL | `GET /api/friend/trade/integral/records` |
| 下游路径 | `GET /integral/records` |
| 鉴权 | 是，普通用户 JWT |

## 2. 业务说明

- 按 **`create_time` 倒序**。
- **最多返回 100 条**（与 TRD / `init.sql` 设计一致）。

## 3. 响应结构

`R<List<IntegralRecordItemVO>>`：每项含 `id`、`type`、`amount`、`balance`、`remark`、`createTime`。

### type（对齐 `tb_integral_record.type`）

| 值 | 含义 |
|----|------|
| 1 | 实名认证赠送 |
| 2 | 交易收入 |
| 3 | 交易支出 |
| 4 | 手动调整 |
