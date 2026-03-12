package com.zxj.gateway;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
@Slf4j
public class SecondHandTradingPlatformGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(SecondHandTradingPlatformGatewayApplication.class, args);
        log.info("SecondHandTradingPlatformGatewayApplication 启动成功");
    }
}
