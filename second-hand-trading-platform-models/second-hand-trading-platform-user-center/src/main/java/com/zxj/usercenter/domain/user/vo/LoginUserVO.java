package com.zxj.usercenter.domain.user.vo;

import lombok.Data;

@Data
public class LoginUserVO {

    /** 用户ID（字符串，避免前端精度丢失） */
    private String userId;

    /** 账号状态：0-禁用，1-正常 */
    private Integer status;

    private String nickName;

    private Integer identity;

    private String headImage;

    private String userKey;
}

