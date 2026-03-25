package com.zxj.api.user.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "管理端用户列表项")
public class UserAdminListVO {

    @Schema(description = "用户ID（字符串）")
    private String userId;

    private String studentId;

    private String name;

    private String email;

    private Integer status;

    private Integer creditScore;

    private Integer certificationStatus;

    private LocalDateTime createTime;
}
