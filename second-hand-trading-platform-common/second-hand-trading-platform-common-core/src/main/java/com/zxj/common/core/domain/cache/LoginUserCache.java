package com.zxj.common.core.domain.cache;

import lombok.Builder;
import lombok.Data;

/**
 * 登录用户缓存, 存在redis中
 */
@Data
@Builder
public class LoginUserCache {
    /** 用户ID（字符串，避免前端精度丢失） */
    private String userId;
    private String nickName;    // 用户昵称
    private Integer identity;   // 1  表示普通用户  2 ： 表示管理员用户
    /** 账号状态：0-禁用，1-正常（普通用户），管理员可为 null */
    private Integer status;
    private String headImage;   // 头像URL
    private String userKey;     // 生成的uuid 作为用户的唯一标识
}
