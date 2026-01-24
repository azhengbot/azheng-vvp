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
 * 工作空间实体
 * 需求：14.1, 14.3
 */
@Entity
@Table(name = "workspaces", indexes = {
    @Index(name = "idx_workspaces_name", columnList = "name")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Workspace {
    
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid2")
    @Column(name = "id", length = 36)
    private String id;
    
    @NotBlank(message = "工作空间名称不能为空")
    @Size(min = 1, max = 255, message = "工作空间名称长度必须在1-255字符之间")
    @Column(name = "name", nullable = false)
    private String name;
    
    @Size(max = 1000, message = "描述长度不能超过1000字符")
    @Column(name = "description", columnDefinition = "text")
    private String description;
    
    @Column(name = "resource_quota", columnDefinition = "jsonb")
    @Convert(converter = JsonConverter.class)
    private Map<String, Object> resourceQuota;
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    
    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
    
    // 工作空间用户关联
    @OneToMany(mappedBy = "workspace", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<UserWorkspace> users = new HashSet<>();
    
    // 工作空间部署
    @OneToMany(mappedBy = "workspace", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Deployment> deployments = new HashSet<>();
    
    // 工作空间会话集群
    @OneToMany(mappedBy = "workspace", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<SessionCluster> sessionClusters = new HashSet<>();
    
    // 工作空间目录
    @OneToMany(mappedBy = "workspace", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Catalog> catalogs = new HashSet<>();
    
    // 工作空间SQL草稿
    @OneToMany(mappedBy = "workspace", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<SqlDraft> sqlDrafts = new HashSet<>();
    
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