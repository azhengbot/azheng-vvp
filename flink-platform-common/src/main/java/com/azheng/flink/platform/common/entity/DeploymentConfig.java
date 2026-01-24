package com.azheng.flink.platform.common.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/**
 * 部署配置实体
 * 需求：4.1, 4.2, 4.3, 4.4, 4.5
 */
@Entity
@Table(name = "deployment_configs", indexes = {
    @Index(name = "idx_deployment_configs_deployment", columnList = "deployment_id"),
    @Index(name = "idx_deployment_configs_key", columnList = "config_key")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeploymentConfig {
    
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid2")
    @Column(name = "id", length = 36)
    private String id;
    
    @NotBlank(message = "部署ID不能为空")
    @Column(name = "deployment_id", nullable = false, length = 36)
    private String deploymentId;
    
    @NotBlank(message = "配置键不能为空")
    @Size(min = 1, max = 255, message = "配置键长度必须在1-255字符之间")
    @Column(name = "config_key", nullable = false)
    private String configKey;
    
    @Column(name = "config_value", columnDefinition = "text")
    private String configValue;
    
    @Size(max = 1000, message = "描述长度不能超过1000字符")
    @Column(name = "description", length = 1000)
    private String description;
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    
    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
    
    // 关联实体
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "deployment_id", insertable = false, updatable = false)
    private Deployment deployment;
    
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
        if (updatedAt == null) {
            updatedAt = Instant.now();
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}