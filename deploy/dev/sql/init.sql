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