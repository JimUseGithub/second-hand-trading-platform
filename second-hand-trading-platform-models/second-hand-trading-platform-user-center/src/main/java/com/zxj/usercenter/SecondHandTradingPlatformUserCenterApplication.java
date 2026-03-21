package com.zxj.usercenter;

import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@Slf4j
@MapperScan("com.zxj.**.mapper")
@EnableFeignClients(basePackages = "com.zxj.api.trade.client")
public class SecondHandTradingPlatformUserCenterApplication {

    public static void main(String[] args) {
        SpringApplication.run(SecondHandTradingPlatformUserCenterApplication.class, args);
        log.info("SecondHandTradingPlatformUserCenterApplication启动成功");
    }
}
