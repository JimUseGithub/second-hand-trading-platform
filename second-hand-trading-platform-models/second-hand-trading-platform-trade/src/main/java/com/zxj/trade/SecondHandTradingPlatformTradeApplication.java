package com.zxj.trade;

import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.zxj.api.trade.client")
@Slf4j
@MapperScan("com.zxj.**.mapper")
public class SecondHandTradingPlatformTradeApplication {

    public static void main(String[] args) {
        SpringApplication.run(SecondHandTradingPlatformTradeApplication.class, args);
        log.info("SecondHandTradingPlatformTradeApplication启动成功");
    }
}
