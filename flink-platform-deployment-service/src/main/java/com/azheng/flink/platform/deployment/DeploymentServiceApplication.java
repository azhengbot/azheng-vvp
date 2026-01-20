package com.azheng.flink.platform.deployment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 部署服务启动类
 */
@SpringBootApplication
public class DeploymentServiceApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(DeploymentServiceApplication.class, args);
    }
}