package com.zxj.common.security.audit;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;

/**
 * 注册 HTTP 全链路审计 Filter，优先级最高。
 */
@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@EnableConfigurationProperties(HttpAuditLoggingProperties.class)
@ConditionalOnProperty(prefix = "zxj.http-audit", name = "enabled", havingValue = "true", matchIfMissing = true)
public class HttpAuditLoggingAutoConfiguration {

    @Bean
    public HttpAuditLoggingFilter httpAuditLoggingFilter(HttpAuditLoggingProperties properties,
                                                         ObjectMapper objectMapper) {
        return new HttpAuditLoggingFilter(properties, objectMapper);
    }

    @Bean
    public FilterRegistrationBean<HttpAuditLoggingFilter> httpAuditLoggingFilterRegistration(
            HttpAuditLoggingFilter filter) {
        FilterRegistrationBean<HttpAuditLoggingFilter> bean = new FilterRegistrationBean<>();
        bean.setFilter(filter);
        bean.setOrder(Ordered.HIGHEST_PRECEDENCE);
        bean.addUrlPatterns("/*");
        bean.setName("httpAuditLoggingFilter");
        return bean;
    }
}
