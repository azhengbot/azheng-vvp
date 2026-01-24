package com.azheng.flink.platform.common.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.Map;

/**
 * 作业执行记录实体
 * 需求：3.2, 3.3, 3.4, 3.5
 */
@Entity
@Table(name = "job_executions", indexes = {
    @Index(name = "idx_job_executions_deployment", columnList = "deployment_id"),
    @Index(name = "idx_job_executions_status", columnList = "status")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobExecution {
    
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid2")
    @Column(name = "id", length = 36)
    private String id;
    
    @NotBlank(message = "部署ID不能为空")
    @Column(name = "deployment_id", nullable = false, length = 36)
    private String deploymentId;
    
    @Column(name = "flink_job_id", length = 100)
    private String flinkJobId;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private JobExecutionStatus status;
    
    @Column(name = "start_time")
    private Instant startTime;
    
    @Column(name = "end_time")
    private Instant endTime;
    
    @Column(name = "execution_config", columnDefinition = "jsonb")
    @Convert(converter = JsonConverter.class)
    private Map<String, Object> executionConfig;
    
    @Column(name = "error_message", columnDefinition = "text")
    private String errorMessage;
    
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
        if (status == null) {
            status = JobExecutionStatus.CREATED;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
    
    /**
     * 作业执行状态枚举
     */
    public enum JobExecutionStatus {
        CREATED("已创建"),
        INITIALIZING("初始化中"),
        RUNNING("运行中"),
        FINISHED("已完成"),
        CANCELED("已取消"),
        FAILED("失败"),
        SUSPENDED("已暂停"),
        RESTARTING("重启中");
        
        private final String description;
        
        JobExecutionStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}