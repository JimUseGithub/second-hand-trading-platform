package com.zxj.trade.client.feign;

import feign.Logger;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 实名校验 Feign 专用配置（由 {@link org.springframework.cloud.openfeign.FeignClient#configuration()} 引入，避免成为全局默认）。
 */
@Configuration(proxyBeanMethods = false)
public class UserCertificationFeignClientConfiguration {

    @Bean
    Logger.Level userCertificationFeignLoggerLevel() {
        return Logger.Level.BASIC;
    }
}
