package com.zxj.system.controller.test;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 测试控制器
 * 用于验证系统基本功能是否正常
 */
@RestController
@RequestMapping("/hello")
@RequiredArgsConstructor
@Slf4j
public class HelloController {

    /**
     * 问候接口
     * @return 问候消息
     */
    @GetMapping("")
    public String hello() {
        log.info("hello world");
        return "hello world";
    }
}