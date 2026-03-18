package com.zxj.usercenter.domain.user.vo;

import lombok.Data;

@Data
public class LoginUserVO {

    private String nickName;

    private Integer identity;

    private String headImage;

    private String userKey;
}

