package com.zxj.usercenter.domain.certification.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserCertificationSubmitDTO {

    @NotBlank
    private String studentId;

    @NotBlank
    private String name;

    @NotBlank
    private String studentCardImg;
}

