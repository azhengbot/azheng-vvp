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
 * 会话集群实体
 * 需求：2.1, 2.2, 2.5, 2.6, 2.7
 */
@Entity
@Table(name = "session_clusters", indexes = {
    @Index(name = "idx_session_clusters_workspace", columnList = "workspace_id"),
    @Index(name = "idx_session_clusters_status", columnList = "status")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionCluster {
    
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid2")
    @Column(name = "id", length = 36)
    private String id;
    
    @NotBlank(message = "工作空间ID不能为空")
    @Column(name = "workspace_id", nullable = false, length = 36)
    private String workspaceId;
    
    @NotBlank(message = "集群名称不能为空")
    @Size(min = 1, max = 255, message = "集群名称长度必须在1-255字符之间")
    @Column(name = "name", nullable = false)
    private String name;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private SessionClusterStatus status;
    
    @Column(name = "resource_config", nullable = false, columnDefinition = "jsonb")
    @Convert(converter = JsonConverter.class)
    private Map<String, Object> resourceConfig;
    
    @LastModifiedDate
    @Column(name = "last_activity", nullable = false)
    private Instant lastActivity;
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    
    // 关联实体
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workspace_id", insertable = false, updatable = false)
    private Workspace workspace;
    
    // 使用此集群的SQL草稿
    @OneToMany(mappedBy = "sessionCluster", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<SqlDraft> sqlDrafts = new HashSet<>();
    
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
        if (lastActivity == null) {
            lastActivity = Instant.now();
        }
        if (status == null) {
            status = SessionClusterStatus.STARTING;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        lastActivity = Instant.now();
    }
    
    /**
     * 会话集群状态枚举
     */
    public enum SessionClusterStatus {
        STARTING("启动中"),
        RUNNING("运行中"),
        STOPPING("停止中"),
        STOPPED("已停止"),
        FAILED("失败");
        
        private final String description;
        
        SessionClusterStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}