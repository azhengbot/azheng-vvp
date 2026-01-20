package com.azheng.flink.platform.core;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 核心API服务启动类
 */
@SpringBootApplication
public class CoreServiceApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(CoreServiceApplication.class, args);
    }
}