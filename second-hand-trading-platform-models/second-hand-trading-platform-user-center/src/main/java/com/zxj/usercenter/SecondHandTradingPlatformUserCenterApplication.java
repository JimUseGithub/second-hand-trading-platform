package com.zxj.usercenter;

import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@Slf4j
@MapperScan("com.zxj.**.mapper")
public class SecondHandTradingPlatformUserCenterApplication {

    public static void main(String[] args) {
        SpringApplication.run(SecondHandTradingPlatformUserCenterApplication.class, args);
        log.info("SecondHandTradingPlatformUserCenterApplication启动成功");
    }
}
