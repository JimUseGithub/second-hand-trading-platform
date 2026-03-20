# API 接口任务清单（对齐 TRD）

生成依据：
- [后端系统架构设计.md](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/docs/trd/%E5%90%8E%E7%AB%AF%E7%B3%BB%E7%BB%9F%E6%9E%B6%E6%9E%84%E8%AE%BE%E8%AE%A1.md)
- 当前代码中的 Controller 扫描结果（system/user-center/trade）

说明：
- [x] 表示已开发（代码中已有对应接口）。
- [ ] 表示未开发（TRD 规划或业务闭环需要，但当前代码未见落地）。
- 路由以网关访问路径为准：`/api/system/**`、`/api/friend/user/**`、`/api/friend/trade/**`（StripPrefix=3）。

## 1. 已实现接口（按微服务）

### 1.1 SystemService（网关前缀 `/api/system/`）

- [x] 管理员登录：`POST /api/system/sys-user/login`（下游：`/sys-user/login`）  
  代码：[SysUserController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/sysuser/SysUserController.java)
- [x] 管理员退出：`DELETE /api/system/sys-user/logout`（下游：`/sys-user/logout`）  
  代码：[SysUserController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/sysuser/SysUserController.java)
- [x] 管理员信息：`GET /api/system/sys-user/info`（下游：`/sys-user/info`）  
  代码：[SysUserController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/sysuser/SysUserController.java)
- [x] 新增管理员（测试用）：`POST /api/system/sys-user/add`（下游：`/sys-user/add`）  
  代码：[SysUserController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/sysuser/SysUserController.java)
- [x] 服务探活：`GET /api/system/hello`（下游：`/hello`）  
  代码：[HelloController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-system/src/main/java/com/zxj/system/controller/test/HelloController.java)

### 1.2 UserCenterService（网关前缀 `/api/friend/user/`）

- [x] 用户注册：`POST /api/friend/user/user/register`（下游：`/user/register`）  
  代码：[UserController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/user/UserController.java)
- [x] 用户登录：`POST /api/friend/user/user/login`（下游：`/user/login`）  
  代码：[UserController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/user/UserController.java)
- [x] 用户退出：`DELETE /api/friend/user/user/logout`（下游：`/user/logout`）  
  代码：[UserController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/user/UserController.java)
- [x] 登录信息：`GET /api/friend/user/user/info`（下游：`/user/info`）  
  代码：[UserController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/user/UserController.java)

- [x] 文件上传：`POST /api/friend/user/file/upload`（下游：`/file/upload`）  
  代码：[FileController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/file/FileController.java)  
  文档：[文件上传API文档介绍.md](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/docs/api/%E6%96%87%E4%BB%B6%E4%B8%8A%E4%BC%A0API%E6%96%87%E6%A1%A3%E4%BB%8B%E7%BB%8D.md)

- [x] 实名认证提交：`POST /api/friend/user/certification/submit`（下游：`/certification/submit`）  
  代码：[UserCertificationController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/certification/UserCertificationController.java)  
  文档：[接口文档-用户端实名认证.md](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/docs/api/%E6%8E%A5%E5%8F%A3%E6%96%87%E6%A1%A3-%E7%94%A8%E6%88%B7%E7%AB%AF%E5%AE%9E%E5%90%8D%E8%AE%A4%E8%AF%81.md)
- [x] 实名认证状态：`GET /api/friend/user/certification/status`（下游：`/certification/status`）  
  代码：[UserCertificationController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/certification/UserCertificationController.java)
- [x] 实名认证详情（当前登录用户）：`GET /api/friend/user/certification/detail`（下游：`/certification/detail`）  
  代码：[UserCertificationController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/certification/UserCertificationController.java)

- [x] 用户管理（内部，供 system 调用）
  - [x] 用户分页：`GET /inner/user/page`
  - [x] 用户状态更新：`PUT /inner/user/status`
  - [x] 实名认证详情（按 userId）：`GET /inner/user/certification/{userId}`
  - [x] 实名认证审核：`PUT /inner/user/certification/audit`（通过后触发 trade-service 赠送 1000 积分）
  - 代码：[InnerUserAdminController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/inner/InnerUserAdminController.java)

- [x] 实名认证校验（内部，供 trade 调用）
  - [x] 当前登录用户是否已实名认证：`GET /inner/certification/certified`
  - 代码：[InnerCertificationController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-user-center/src/main/java/com/zxj/usercenter/controller/inner/InnerCertificationController.java)

### 1.3 TradeService（网关前缀 `/api/friend/trade/`）

- [x] 服务探活：`GET /api/friend/trade/`（下游：`/`）  
  代码：[HelloController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/test/HelloController.java)
- [x] 实名认证赠送积分（内部，供 user-service 调用）：`POST /inner/integral/certification/reward?userId=...`  
  代码：[InnerIntegralController](file:///c:/Users/23062/IdeaProjects/second-hand-trading-platform/second-hand-trading-platform-models/second-hand-trading-platform-trade/src/main/java/com/zxj/trade/controller/inner/InnerIntegralController.java)

## 2. 待实现接口（建议按优先级推进）

### 2.1 P0（先实现：打通“交易闭环”）

- [ ] UserCenterService：用户状态 + 实名认证校验接口（供 trade 下单/发布前校验）
- [ ] TradeService：商品分类
  - [ ] 分类列表查询
  - [ ] 分类新增/编辑/删除/排序（供 system 后台管理调用）
- [ ] TradeService：商品发布与管理
  - [ ] 商品发布（发布前调用 user-service 认证校验）
  - [ ] 商品下架/上架
  - [ ] 商品详情
  - [ ] 商品列表（最新/分类筛选）
  - [ ] 商品搜索（标题模糊）
- [ ] TradeService：订单管理
  - [ ] 积分下单（创建订单 + 冻结积分 + 更新商品状态，同一事务）
  - [ ] 订单列表（我买的/我卖的）
  - [ ] 订单详情
  - [ ] 确认收货（更新订单 + 解冻并划转积分 + 写流水，同一事务）
  - [ ] 超时自动确认（定时任务）
- [ ] TradeService：积分体系（对外）
  - [ ] 积分余额查询
  - [ ] 积分流水查询（按时间倒序，最多100条）

### 2.2 P1（再实现：信用体系与跨服务校验）

- [ ] TradeService：订单校验接口（供 user-service 评价前校验“已完成/评价权限”）
- [ ] UserCenterService：信用体系
  - [ ] 信用分查询
  - [ ] 评价提交（依赖 TradeService 的订单校验）
  - [ ] 评价记录查询

### 2.3 P2（最后实现：SystemService 对外管理接口聚合）

- [ ] SystemService：数据概览（用户数、商品数、订单数、积分流水概览）
- [ ] SystemService：用户管理（对外接口；内部调用 user-service `/inner/user/**`）
  - [ ] 用户列表查询
  - [ ] 账号禁用/启用
  - [ ] 实名认证详情查看
  - [ ] 实名认证审核
- [ ] SystemService：分类管理（对外接口；内部调用 trade-service）
- [ ] SystemService：订单管理（对外接口；内部调用 trade-service）
- [ ] SystemService：积分手动调整（对外接口；内部调用 trade-service）
- [ ] SystemService：管理员操作记录（写入 `tb_sys_operation`，审计“审核/禁用/调分”等）

## 3. 先后关系（依赖链）

- 账号体系（用户登录/认证提交/管理员审核）  
  → 交易前置校验（用户状态 + 实名认证校验）  
  → 商品（分类 → 发布 → 列表/详情/搜索）  
  → 积分（余额/流水）  
  → 下单（冻结积分）  
  → 确认收货（划转积分 + 流水）  
  → 评价（依赖订单完成校验）  
  → 管理端聚合（system 对外封装内部能力）

