package com.zxj.system;


import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * @author 23062
 */
@SpringBootApplication
@Slf4j
@MapperScan("com.zxj.**.mapper")
@EnableFeignClients(basePackages = {"com.zxj.api.trade.client", "com.zxj.api.user.client"})
public class SecondHandTradingPlatformSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(SecondHandTradingPlatformSystemApplication.class, args);
        log.info("SecondHandTradingPlatformSystemApplication 启动成功");
    }
}
