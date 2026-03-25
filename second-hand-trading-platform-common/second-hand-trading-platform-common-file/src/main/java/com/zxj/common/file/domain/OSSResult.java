package com.zxj.common.file.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * OSS返回结果
 */
@Getter
@Setter
@Schema(name = "OSSResult", description = "OSS返回结果")
public class OSSResult {

    /**
     * 可持久化到业务的完整访问 URL（已含 {@code file.oss.downloadUrl} 前缀），前端可直接存入头像、封面等字段。
     */
    @Schema(description = "完整图片 URL（含 OSS 访问前缀），可直接落库")
    private String name;

    /**
     * 对象状态：true成功，false失败
     */
    @Schema(description = "对象状态：true成功，false失败")
    private boolean success;
}
