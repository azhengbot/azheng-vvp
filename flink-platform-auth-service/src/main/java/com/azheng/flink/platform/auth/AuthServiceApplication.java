package com.azheng.flink.platform.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * 认证授权服务启动类
 */
@SpringBootApplication
@EnableJpaRepositories(basePackages = "com.azheng.flink.platform.common.repository")
@EntityScan(basePackages = "com.azheng.flink.platform.common.entity")
@EnableJpaAuditing
public class AuthServiceApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}