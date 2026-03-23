package com.zxj.common.core.config;

import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 修复前后端联调中“Long -> 前端 int 精度丢失”的问题：
 * <ul>
 *     <li>后端 JSON 中凡是 {@code Long/long} 类型都会序列化为带引号的字符串</li>
 *     <li>避免 JS/前端将大整数当作 number 导致 MAX_SAFE_INTEGER 之外截断</li>
 * </ul>
 */
@Configuration(proxyBeanMethods = false)
public class JacksonLongAsStringConfig {

    @Bean
    Jackson2ObjectMapperBuilderCustomizer longAsStringCustomizer() {
        return builder -> {
            // 包装类型
            builder.serializerByType(Long.class, ToStringSerializer.instance);
            // 基本类型
            builder.serializerByType(Long.TYPE, ToStringSerializer.instance);
        };
    }
}

