package com.azheng.flink.platform.common.config;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * 测试配置类
 */
@SpringBootConfiguration
@EnableAutoConfiguration
@EnableJpaRepositories(basePackages = "com.azheng.flink.platform.common.repository")
@EntityScan(basePackages = "com.azheng.flink.platform.common.entity")
@EnableJpaAuditing
public class TestConfig {
}