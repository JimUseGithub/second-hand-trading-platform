# 管理端 — 数据概览

关联代码：[AdminDashboardController.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminDashboardController.java)  
聚合：[AdminDashboardService.java](../../../second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/service/dashboard/AdminDashboardService.java)  
内部依赖：user-service `GET /inner/user/stats/overview`、trade-service `GET /inner/stats/overview`

## 1. 接口说明

| 项目 | 内容 |
|------|------|
| HTTP 方法 | `GET` |
| 网关完整 URL | `GET /api/system/dashboard/overview` |
| 直连 service URL | `GET http://{host}:9201/dashboard/overview` |
| 鉴权 | 管理员 JWT，`Authorization: Bearer {token}` |
| 响应 | `R<AdminDashboardOverviewVO>` |

## 2. 响应字段（`data`）

| 字段 | 类型 | 说明 |
|------|------|------|
| userTotal | string | `tb_user` 注册用户总数 |
| goodsTotal | string | `tb_goods` 商品总数 |
| orderTotal | string | `tb_order` 订单总数 |
| integralRecordTotal | string | `tb_integral_record` 流水总条数 |
| integralRecordTodayCount | string | 当日新增流水条数（服务所在时区当天 0 点起） |
| integralNetAmountToday | string | 当日流水 `amount` 求和（可正可负） |

## 3. 成功示例

```json
{
  "code": 1000,
  "msg": "操作成功",
  "data": {
    "userTotal": "42",
    "goodsTotal": "100",
    "orderTotal": "15",
    "integralRecordTotal": "200",
    "integralRecordTodayCount": "8",
    "integralNetAmountToday": "-500"
  }
}
```

## 4. curl

```bash
curl -s "http://localhost:9201/dashboard/overview" -H "Authorization: Bearer YOUR_ADMIN_TOKEN"
```
