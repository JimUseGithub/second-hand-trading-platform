package com.zxj.trade;

import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@Slf4j
@MapperScan("com.zxj.**.mapper")
public class SecondHandTradingPlatformTradeApplication {

    public static void main(String[] args) {
        SpringApplication.run(SecondHandTradingPlatformTradeApplication.class, args);
        log.info("SecondHandTradingPlatformTradeApplication启动成功");
    }
}
