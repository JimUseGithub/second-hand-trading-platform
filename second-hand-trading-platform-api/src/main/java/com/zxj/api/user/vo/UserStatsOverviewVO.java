package com.zxj.api.user.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户侧统计数据（管理端概览，来源 tb_user 行数）。
 */
@Data
@Schema(description = "用户统计概览")
public class UserStatsOverviewVO {

    @Schema(description = "注册用户总数")
    private String userTotal;
}
