# API 接口任务清单（对齐 TRD）

生成依据：

- [后端系统架构设计.md](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/docs/trd/%E5%90%8E%E7%AB%AF%E7%B3%BB%E7%BB%9F%E6%9E%B6%E6%9E%84%E8%AE%BE%E8%AE%A1.md)
- 当前代码中的 Controller 扫描结果（system/user-center/trade）

说明：

- 表示已开发（代码中已有对应接口）。
- 表示未开发（TRD 规划或业务闭环需要，但当前代码未见落地）。
- 路由以网关访问路径为准：`/api/system/**`、`/api/friend/user/**`、`/api/friend/trade/**`（StripPrefix=3）。

## 1. 已实现接口（按微服务）

### 1.1 SystemService（网关前缀 `/api/system/`）

- 管理员登录：`POST /api/system/sys-user/login`（下游：`/sys-user/login`）  
代码：[SysUserController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/sysuser/SysUserController.java)
- 管理员退出：`DELETE /api/system/sys-user/logout`（下游：`/sys-user/logout`）  
代码：[SysUserController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/sysuser/SysUserController.java)
- 管理员信息：`GET /api/system/sys-user/info`（下游：`/sys-user/info`）  
代码：[SysUserController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/sysuser/SysUserController.java)
- 新增管理员（测试用）：`POST /api/system/sys-user/add`（下游：`/sys-user/add`）  
代码：[SysUserController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/sysuser/SysUserController.java)
- 服务探活：`GET /api/system/hello`（下游：`/hello`）  
代码：[HelloController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/test/HelloController.java)
- 数据概览：`GET /api/system/dashboard/overview`（下游：`/dashboard/overview`；聚合 user-service、trade-service）  
代码：[AdminDashboardController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminDashboardController.java)  
文档：[admin-dashboard-overview.md](../api/system/admin-dashboard-overview.md)
- 用户管理（聚合）：`/api/system/user/**` → user-service `/inner/user/**`；写审计见 `tb_sys_operation`  
代码：[AdminUserController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminUserController.java)
- 订单查询（聚合）：`GET /api/system/order/page`、`GET /api/system/order/detail/{orderId}` → trade `/inner/order/admin/**`  
代码：[AdminOrderController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminOrderController.java)
- 积分手动调整（聚合）：`POST /api/system/integral/adjust` → trade `/inner/integral/admin/adjust`；成功写审计  
代码：[AdminIntegralController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminIntegralController.java)

### 1.2 UserCenterService（网关前缀 `/api/friend/user/`）

- 用户注册：`POST /api/friend/user/user/register`（下游：`/user/register`）  
代码：[UserController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/user/UserController.java)
- 用户登录：`POST /api/friend/user/user/login`（下游：`/user/login`）  
代码：[UserController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/user/UserController.java)
- 用户退出：`DELETE /api/friend/user/user/logout`（下游：`/user/logout`）  
代码：[UserController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/user/UserController.java)
- 登录信息：`GET /api/friend/user/user/info`（下游：`/user/info`）  
代码：[UserController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/user/UserController.java)
- 文件上传：`POST /api/friend/user/file/upload`（下游：`/file/upload`）  
代码：[FileController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/file/FileController.java)  
文档：[user-center/file-upload.md](../api/user-center/file-upload.md)
- 实名认证提交：`POST /api/friend/user/certification/submit`（下游：`/certification/submit`）  
代码：[UserCertificationController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/certification/UserCertificationController.java)  
文档索引：[user-center/README.md](../api/user-center/README.md)（含 `certification-*.md`）
- 实名认证状态：`GET /api/friend/user/certification/status`（下游：`/certification/status`）  
代码：[UserCertificationController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/certification/UserCertificationController.java)
- 实名认证详情（当前登录用户）：`GET /api/friend/user/certification/detail`（下游：`/certification/detail`）  
代码：[UserCertificationController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/certification/UserCertificationController.java)
- 用户管理（内部，供 system 调用）
  - 用户分页：`GET /inner/user/page`
  - 用户状态更新：`PUT /inner/user/status`
  - 实名认证详情（按 userId）：`GET /inner/user/certification/{userId}`
  - 实名认证审核：`PUT /inner/user/certification/audit`（通过后触发 trade-service 赠送 1000 积分）
  - 数据统计（用户数）：`GET /inner/user/stats/overview`
  - 代码：[InnerUserAdminController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/inner/InnerUserAdminController.java)
- 实名认证校验（内部，供 trade 调用）
  - 校验用户状态 + 实名认证：`GET /inner/certification/validate`
  - 代码：[InnerCertificationController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/inner/InnerCertificationController.java)
- 信用体系（C 端）
  - 信用分查询：`GET /api/friend/user/credit/score`（下游：`/credit/score`）
  - 评价提交：`POST /api/friend/user/credit/submit`（下游：`/credit/submit`）
  - 评价记录：`GET /api/friend/user/credit/records`（下游：`/credit/records`）
  - 代码：[CreditController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/credit/CreditController.java)

### 1.3 TradeService（网关前缀 `/api/friend/trade/`）

- 服务探活：`GET /api/friend/trade/`（下游：`/`）  
代码：[HelloController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/test/HelloController.java)
- 实名认证赠送积分（内部，供 user-service 调用）：`POST /inner/integral/certification/reward?userId=...`  
代码：[InnerIntegralController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/inner/InnerIntegralController.java)
- 商品分类（C 端列表）：`GET /api/friend/trade/goods-category/list`（下游：`/goods-category/list`）  
  代码：[GoodsCategoryController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/category/GoodsCategoryController.java)
- 商品分类（内部，供 system 调用）：`/inner/goods-category/**`  
  代码：[InnerGoodsCategoryController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/inner/InnerGoodsCategoryController.java)
- 商品（C 端）：`/goods/**`（列表/详情/发布/编辑/删除/上下架/我的商品）  
  代码：[GoodsController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/goods/GoodsController.java)
- 商品（内部，供 system 调用）：`/inner/goods/**`  
  代码：[InnerGoodsController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/inner/InnerGoodsController.java)
- 订单（C 端）：`/order/**`（下单、我买的/我卖的列表、详情、买家确认收货）  
  代码：[OrderController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/order/OrderController.java)
- 积分（C 端）：`GET /integral/balance`、`GET /integral/records`（余额、流水最多 100 条）  
  代码：[IntegralController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/integral/IntegralController.java)
- 订单校验（内部，供 user-service 评价前校验）：`GET /inner/order/validate-credit`  
  代码：[InnerOrderController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/inner/InnerOrderController.java)
- 订单管理（内部，供 system-service）：`GET /inner/order/admin/page`、`GET /inner/order/admin/detail/{orderId}`  
  代码：[InnerOrderController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/inner/InnerOrderController.java)
- 积分手动调整（内部，供 system-service）：`POST /inner/integral/admin/adjust`  
  代码：[InnerIntegralController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/inner/InnerIntegralController.java)
- 数据统计（内部，供 system-service 概览）：`GET /inner/stats/overview`  
  代码：[InnerStatsController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/inner/InnerStatsController.java)

## 2. 待实现接口（建议按优先级推进）

### 2.1 P0（先实现：打通“交易闭环”）

- [x] UserCenterService：用户状态 + 实名认证校验接口（供 trade 下单/发布前校验）
- [x] TradeService：商品分类
  - [x] 分类列表查询
  - [x] 分类新增/编辑/删除/排序（供 system 后台管理调用）
- [x] TradeService：商品发布与管理
  - [x] 商品发布（发布前调用 user-service 认证校验）
  - [x] 商品下架/上架
  - [x] 商品详情
  - [x] 商品列表（最新/分类筛选）
  - [x] 商品搜索（标题模糊）
- [x] TradeService：订单管理
  - [x] 积分下单（创建订单 + 冻结积分 + 更新商品状态，同一事务）
  - [x] 订单列表（我买的/我卖的）
  - [x] 订单详情
  - [x] 确认收货（更新订单 + 解冻并划转积分 + 写流水，同一事务）
- [x] TradeService：积分体系（对外）
  - [x] 积分余额查询
  - [x] 积分流水查询（按时间倒序，最多100条）

### 2.2 P1（再实现：信用体系与跨服务校验）

- [x] TradeService：订单校验接口（供 user-service 评价前校验“已完成/评价权限”）
- [x] UserCenterService：信用体系
  - [x] 信用分查询
  - [x] 评价提交（依赖 TradeService 的订单校验）
  - [x] 评价记录查询

### 2.3 P2（最后实现：SystemService 对外管理接口聚合）

- [x] SystemService：数据概览（用户数、商品数、订单数、积分流水概览）  
  网关：`GET /api/system/dashboard/overview`；代码：[AdminDashboardController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminDashboardController.java)
- [x] SystemService：用户管理（对外接口；内部调用 user-service `/inner/user/**`）  
  网关前缀 `/api/system/user/**`（`AdminUserController` 聚合 + 状态/审核/调分审计）；内部接口仍见 user-service `/inner/user/**`
  - [x] 用户列表查询
  - [x] 账号禁用/启用
  - [x] 实名认证详情查看
  - [x] 实名认证审核
- [x] SystemService：分类管理（对外接口；内部调用 trade-service）  
  代码：[AdminGoodsCategoryController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminGoodsCategoryController.java)
- [x] SystemService：商品管理（对外接口；内部调用 trade-service `/inner/goods/**`）  
  代码：[AdminGoodsController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminGoodsController.java)
- [x] SystemService：订单管理（对外接口；内部调用 trade-service）  
  网关：`GET /api/system/order/page`、`GET /api/system/order/detail/{orderId}`；代码：[AdminOrderController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminOrderController.java)；trade：`/inner/order/admin/**`
- [x] SystemService：积分手动调整（对外接口；内部调用 trade-service）  
  网关：`POST /api/system/integral/adjust`；代码：[AdminIntegralController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminIntegralController.java)；trade：`POST /inner/integral/admin/adjust`
- [x] SystemService：管理员操作记录（写入 `tb_sys_operation`，审计「审核/禁用/调分」等）  
  代码：[SysOperationRecorder](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/service/audit/SysOperationRecorder.java)、[AdminUserController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminUserController.java)（`USER_STATUS`、`CERTIFICATION_AUDIT`）、[AdminIntegralController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/admin/AdminIntegralController.java)（`INTEGRAL_MANUAL`）

## 3. 先后关系（依赖链）

- 账号体系（用户登录/认证提交/管理员审核）  
→ 交易前置校验（用户状态 + 实名认证校验）  
→ 商品（分类 → 发布 → 列表/详情/搜索）  
→ 积分（余额/流水）  
→ 下单（冻结积分）  
→ 确认收货（划转积分 + 流水）  
→ 评价（依赖订单完成校验）  
→ 管理端聚合（system 对外封装内部能力）

