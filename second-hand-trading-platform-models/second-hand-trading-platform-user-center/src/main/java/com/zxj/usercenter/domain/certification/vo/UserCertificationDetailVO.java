package com.zxj.usercenter.domain.certification.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserCertificationDetailVO {

    private String studentId;

    private String name;

    private String studentCardImg;

    private Integer auditStatus;

    private String auditReason;

    private LocalDateTime auditTime;

    private LocalDateTime createTime;
}

