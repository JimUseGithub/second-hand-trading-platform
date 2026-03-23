package com.zxj.usercenter.domain.admin.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserAdminListVO {

    /**
     * 用户ID以字符串返回，避免前端 JS number 精度丢失。
     */
    private String userId;

    private String studentId;

    private String name;

    private String email;

    private Integer status;

    private Integer creditScore;

    private Integer certificationStatus;

    private LocalDateTime createTime;
}

