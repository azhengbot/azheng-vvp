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
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 部署实体
 * 需求：3.1, 3.2, 3.3, 3.5, 3.6, 3.7, 3.8
 */
@Entity
@Table(name = "deployments", indexes = {
    @Index(name = "idx_deployments_workspace", columnList = "workspace_id"),
    @Index(name = "idx_deployments_status", columnList = "status"),
    @Index(name = "idx_deployments_created_by", columnList = "created_by")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Deployment {
    
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid2")
    @Column(name = "id", length = 36)
    private String id;
    
    @NotBlank(message = "工作空间ID不能为空")
    @Column(name = "workspace_id", nullable = false, length = 36)
    private String workspaceId;
    
    @NotBlank(message = "部署名称不能为空")
    @Size(min = 1, max = 255, message = "部署名称长度必须在1-255字符之间")
    @Column(name = "name", nullable = false)
    private String name;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 50)
    private DeploymentType type;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private DeploymentStatus status;
    
    @Column(name = "job_definition", nullable = false, columnDefinition = "jsonb")
    @Convert(converter = JsonConverter.class)
    private Map<String, Object> jobDefinition;
    
    @Column(name = "configuration", columnDefinition = "jsonb")
    @Convert(converter = JsonConverter.class)
    private Map<String, Object> configuration;
    
    @Column(name = "created_by", length = 36)
    private String createdBy;
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    
    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
    
    // 关联实体
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workspace_id", insertable = false, updatable = false)
    private Workspace workspace;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", insertable = false, updatable = false)
    private User createdByUser;
    
    // 作业执行记录
    @OneToMany(mappedBy = "deployment", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<JobExecution> jobExecutions = new HashSet<>();
    
    // 部署配置
    @OneToMany(mappedBy = "deployment", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<DeploymentConfig> deploymentConfigs = new HashSet<>();
    
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
        if (updatedAt == null) {
            updatedAt = Instant.now();
        }
        if (status == null) {
            status = DeploymentStatus.CREATED;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
    
    /**
     * 部署类型枚举
     */
    public enum DeploymentType {
        SQL("SQL作业"),
        JAR("JAR作业"),
        PYTHON("Python作业");
        
        private final String description;
        
        DeploymentType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 部署状态枚举
     */
    public enum DeploymentStatus {
        CREATED("已创建"),
        STARTING("启动中"),
        RUNNING("运行中"),
        STOPPING("停止中"),
        STOPPED("已停止"),
        FAILED("失败"),
        CANCELLED("已取消");
        
        private final String description;
        
        DeploymentStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}