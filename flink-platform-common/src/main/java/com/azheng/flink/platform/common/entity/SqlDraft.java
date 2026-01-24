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
 * SQL草稿实体
 * 需求：1.2
 */
@Entity
@Table(name = "sql_drafts", indexes = {
    @Index(name = "idx_sql_drafts_workspace", columnList = "workspace_id"),
    @Index(name = "idx_sql_drafts_created_by", columnList = "created_by")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SqlDraft {
    
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid2")
    @Column(name = "id", length = 36)
    private String id;
    
    @NotBlank(message = "工作空间ID不能为空")
    @Column(name = "workspace_id", nullable = false, length = 36)
    private String workspaceId;
    
    @NotBlank(message = "草稿名称不能为空")
    @Size(min = 1, max = 255, message = "草稿名称长度必须在1-255字符之间")
    @Column(name = "name", nullable = false)
    private String name;
    
    @Column(name = "sql_content", columnDefinition = "text")
    private String sqlContent;
    
    @Column(name = "session_cluster_id", length = 36)
    private String sessionClusterId;
    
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
    @JoinColumn(name = "session_cluster_id", insertable = false, updatable = false)
    private SessionCluster sessionCluster;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", insertable = false, updatable = false)
    private User createdByUser;
    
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