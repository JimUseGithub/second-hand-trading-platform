package com.zxj.common.security.audit;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * HTTP 请求-响应全链路审计日志配置。
 */
@Data
@ConfigurationProperties(prefix = "zxj.http-audit")
public class HttpAuditLoggingProperties {

    /**
     * 是否启用（默认开启）。
     */
    private boolean enabled = true;

    /**
     * 单段请求体/响应体写入日志的最大字节数（超出则截断并标注）。
     */
    private int maxBodyBytes = 512 * 1024;

    /**
     * 跳过的路径（Ant 风格），如 /actuator/**。
     */
    private List<String> excludePatterns = new ArrayList<>(List.of("/actuator/**"));

    /**
     * 日志中需脱敏的 Header 名（大小写不敏感）。
     */
    private List<String> sensitiveHeaders = new ArrayList<>(List.of(
            "authorization", "cookie", "set-cookie"
    ));
}
