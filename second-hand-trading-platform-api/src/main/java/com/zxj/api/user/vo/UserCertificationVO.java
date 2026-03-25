package com.zxj.api.user.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserCertificationVO {

    private String userId;

    private String studentId;

    private String name;

    private String studentCardImg;

    private Integer auditStatus;

    private String auditReason;

    private LocalDateTime auditTime;

    private LocalDateTime createTime;
}
