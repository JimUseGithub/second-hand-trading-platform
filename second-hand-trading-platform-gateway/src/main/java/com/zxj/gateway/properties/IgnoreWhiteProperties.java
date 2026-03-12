package com.zxj.gateway.properties;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
@Configuration
@RefreshScope
@ConfigurationProperties(prefix = "zxj.security.ignore")
@Slf4j
//从nacos读取所有前缀为：security.ignore
public class IgnoreWhiteProperties {
    /**
     * 放行白名单配置，网关不校验此处的白名单
     */
    private List<String> whites = new ArrayList<>();

    @PostConstruct
    public void init() {
        log.info("初始化白名单配置：{}", whites);
    }

}
