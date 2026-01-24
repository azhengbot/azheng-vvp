package com.azheng.flink.platform.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * JPA配置类
 * 启用JPA审计、仓库和事务管理
 */
@Configuration
@EnableJpaAuditing
@EnableJpaRepositories(basePackages = "com.azheng.flink.platform")
@EnableTransactionManagement
public class JpaConfig {
}