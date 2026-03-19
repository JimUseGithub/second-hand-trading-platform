package com.zxj.usercenter.domain.certification.vo;

import lombok.Data;

@Data
public class UserCertificationStatusVO {

    private Boolean submitted;

    private Integer auditStatus;

    private String auditReason;
}

