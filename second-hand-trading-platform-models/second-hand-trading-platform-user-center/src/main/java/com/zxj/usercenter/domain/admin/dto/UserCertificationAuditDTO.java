package com.zxj.usercenter.domain.admin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserCertificationAuditDTO {

    @NotNull
    private Long userId;

    @NotNull
    @Min(1)
    @Max(2)
    private Integer auditStatus;

    private String auditReason;
}

