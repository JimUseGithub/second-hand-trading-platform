-- 创建数据库
CREATE DATABASE IF NOT EXISTS `second_hand_trading_platform`
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE `second_hand_trading_platform`;

-- 系统用户表（已存在）

drop table if exists `tb_sys_user`;
create table `tb_sys_user`
(
    user_id      bigint unsigned not null comment '用户id（主键）',
    user_account varchar(20)     not null comment '账号',
    nick_name    varchar(20) comment '昵称',
    password     char(60)        not null comment '密码',
    create_by    bigint unsigned not null comment '创建人',
    create_time  datetime        not null comment '创建时间',
    update_by    bigint unsigned comment '更新人',
    update_time  datetime comment '更新时间',
    primary key (`user_id`),
    unique key `idx_user_account` (`user_account`)
) engine = InnoDB
  default charset = utf8mb4
    comment '系统管理员用户表';

drop table if exists `tb_sys_operation`;
create table `tb_sys_operation`
(
    id          bigint unsigned not null comment '主键',
    sys_user_id bigint unsigned not null comment '管理员用户id',
    operation   varchar(50)     not null comment '操作类型',
    remark      varchar(255) comment '备注',
    create_time datetime        not null comment '操作时间',
    primary key (`id`),
    key `idx_sys_user_time` (`sys_user_id`, `create_time`)
) engine = InnoDB
  default charset = utf8mb4
    comment '管理员操作记录表';

drop table if exists `tb_user`;
create table `tb_user`
(
    user_id      bigint unsigned not null comment '用户id（主键）',
    student_id   varchar(20)     not null comment '学号',
    name         varchar(20)     not null comment '姓名',
    email        varchar(100)    not null comment '邮箱',
    password     char(60)        not null comment '密码',
    status       tinyint         not null default 1 comment '账号状态：0-禁用，1-正常',
    credit_score int             not null default 100 comment '信用分',
    create_time  datetime        not null comment '创建时间',
    update_time  datetime comment '更新时间',
    primary key (`user_id`),
    unique key `uk_student_id` (`student_id`),
    unique key `uk_email` (`email`),
    key `idx_user_status` (`status`)
) engine = InnoDB
  default charset = utf8mb4
    comment '用户表';

drop table if exists `tb_user_certification`;
create table `tb_user_certification`
(
    id               bigint unsigned not null comment '主键',
    user_id          bigint unsigned not null comment '用户id',
    student_id       varchar(20)     not null comment '学号',
    name             varchar(20)     not null comment '姓名',
    student_card_img varchar(255)    not null comment '学生证照片路径',
    audit_status     tinyint         not null default 0 comment '审核状态：0-待审核，1-通过，2-驳回',
    audit_reason     varchar(100) comment '驳回原因',
    audit_time       datetime comment '审核时间',
    create_time      datetime        not null comment '提交时间',
    update_time      datetime comment '更新时间',
    primary key (`id`),
    unique key `uk_user_cert` (`user_id`),
    key `idx_audit_status_time` (`audit_status`, `create_time`)
) engine = InnoDB
  default charset = utf8mb4
    comment '用户实名认证表';

drop table if exists `tb_credit_record`;
create table `tb_credit_record`
(
    id          bigint unsigned not null comment '主键',
    order_id    bigint unsigned not null comment '订单id',
    rater_id    bigint unsigned not null comment '评价人用户id',
    ratee_id    bigint unsigned not null comment '被评价人用户id',
    type        tinyint         not null comment '评价类型：1-好评，2-差评',
    score_delta smallint        not null comment '分数变动：好评+5，差评-10',
    create_time datetime        not null comment '评价时间',
    primary key (`id`),
    unique key `uk_order_rater` (`order_id`, `rater_id`),
    key `idx_ratee_time` (`ratee_id`, `create_time`)
) engine = InnoDB
  default charset = utf8mb4
    comment '信用评价记录表';

drop table if exists `tb_goods_category`;
create table `tb_goods_category`
(
    category_id bigint unsigned not null comment '分类id',
    name        varchar(20)     not null comment '分类名称',
    sort        int             not null default 0 comment '排序，越小越靠前',
    create_time datetime        not null comment '创建时间',
    update_time datetime comment '更新时间',
    primary key (`category_id`),
    unique key `uk_category_name` (`name`),
    key `idx_category_sort` (`sort`)
) engine = InnoDB
  default charset = utf8mb4
    comment '商品分类表';

drop table if exists `tb_goods`;
create table `tb_goods`
(
    goods_id         bigint unsigned not null comment '商品id',
    seller_id        bigint unsigned not null comment '卖家用户id',
    category_id      bigint unsigned not null comment '分类id',
    title            varchar(64)     not null comment '标题',
    condition_level  tinyint         not null comment '成色等级',
    price            int unsigned    not null comment '价格（积分）',
    detail           varchar(500)    not null comment '详情',
    trade_type       tinyint         not null comment '交易方式：1-当面交易，2-线下自提',
    status           tinyint         not null default 0 comment '商品状态：0-上架，1-已下架，2-已下单',
    source           tinyint         not null default 1 comment '商品来源：1-普通用户，2-平台官方',
    create_time      datetime        not null comment '发布时间',
    update_time      datetime comment '更新时间',
    primary key (`goods_id`),
    key `idx_category_status_time` (`category_id`, `status`, `create_time`),
    key `idx_seller_status_time` (`seller_id`, `status`, `create_time`),
    key `idx_goods_title` (`title`),
    key `idx_goods_source` (`source`)
) engine = InnoDB
  default charset = utf8mb4
    comment '商品表';

drop table if exists `tb_goods_image`;
create table `tb_goods_image`
(
    id          bigint unsigned not null comment '主键',
    goods_id    bigint unsigned not null comment '商品id',
    image_path  varchar(255)    not null comment '图片路径',
    sort        int             not null default 0 comment '排序',
    create_time datetime        not null comment '创建时间',
    primary key (`id`),
    key `idx_goods_sort` (`goods_id`, `sort`)
) engine = InnoDB
  default charset = utf8mb4
    comment '商品图片表';

drop table if exists `tb_order`;
create table `tb_order`
(
    order_id     bigint unsigned not null comment '订单id',
    goods_id     bigint unsigned not null comment '商品id',
    buyer_id     bigint unsigned not null comment '买家用户id',
    seller_id    bigint unsigned not null comment '卖家用户id',
    price        int unsigned    not null comment '成交积分',
    status       tinyint         not null default 0 comment '订单状态：0-待确认收货，1-已完成',
    trade_type   tinyint         not null comment '交易方式：1-当面交易，2-线下自提',
    create_time  datetime        not null comment '下单时间',
    confirm_time datetime comment '确认收货时间',
    primary key (`order_id`),
    unique key `uk_goods_order` (`goods_id`),
    key `idx_buyer_status_time` (`buyer_id`, `status`, `create_time`),
    key `idx_seller_status_time` (`seller_id`, `status`, `create_time`),
    key `idx_order_status_time` (`status`, `create_time`)
) engine = InnoDB
  default charset = utf8mb4
    comment '订单表';

drop table if exists `tb_user_integral`;
create table `tb_user_integral`
(
    id            bigint unsigned not null comment '主键',
    user_id       bigint unsigned not null comment '用户id',
    balance       int unsigned    not null default 0 comment '可用积分',
    frozen_balance int unsigned   not null default 0 comment '冻结积分',
    create_time   datetime        not null comment '创建时间',
    update_time   datetime comment '更新时间',
    primary key (`id`),
    unique key `uk_user_integral` (`user_id`)
) engine = InnoDB
  default charset = utf8mb4
    comment '用户积分账户表';

drop table if exists `tb_integral_record`;
create table `tb_integral_record`
(
    id          bigint unsigned not null comment '主键',
    user_id     bigint unsigned not null comment '用户id',
    type        tinyint         not null comment '类型：1-实名认证赠送，2-交易收入，3-交易支出，4-手动调整',
    amount      int             not null comment '变动积分（正增负减）',
    balance     int unsigned    not null comment '变动后余额',
    remark      varchar(100) comment '备注',
    create_time datetime        not null comment '创建时间',
    primary key (`id`),
    key `idx_user_time` (`user_id`, `create_time`)
) engine = InnoDB
  default charset = utf8mb4
    comment '积分流水表';
