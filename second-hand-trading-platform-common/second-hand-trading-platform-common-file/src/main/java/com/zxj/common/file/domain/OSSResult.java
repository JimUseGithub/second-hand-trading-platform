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
     * 文件唯一标识
     */
    @Schema(description = "文件唯一标识")
    private String name;

    /**
     * 对象状态：true成功，false失败
     */
    @Schema(description = "对象状态：true成功，false失败")
    private boolean success;
}
