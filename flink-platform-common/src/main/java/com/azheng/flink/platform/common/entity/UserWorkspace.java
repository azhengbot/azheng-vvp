package com.azheng.flink.platform.common.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.Map;

/**
 * 用户工作空间关联实体
 * 需求：13.2, 14.2, 19.1, 19.2
 */
@Entity
@Table(name = "user_workspaces")
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@IdClass(UserWorkspaceId.class)
public class UserWorkspace {
    
    @Id
    @Column(name = "user_id", length = 36)
    private String userId;
    
    @Id
    @Column(name = "workspace_id", length = 36)
    private String workspaceId;
    
    @NotBlank(message = "角色不能为空")
    @Column(name = "role", nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    private WorkspaceRole role;
    
    @Column(name = "permissions", columnDefinition = "jsonb")
    @Convert(converter = JsonConverter.class)
    private Map<String, Object> permissions;
    
    @CreatedDate
    @Column(name = "joined_at", nullable = false, updatable = false)
    private Instant joinedAt;
    
    // 关联实体
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workspace_id", insertable = false, updatable = false)
    private Workspace workspace;
    
    @PrePersist
    protected void onCreate() {
        if (joinedAt == null) {
            joinedAt = Instant.now();
        }
    }
    
    /**
     * 工作空间角色枚举
     */
    public enum WorkspaceRole {
        OWNER("workspace:*"),
        ADMIN("workspace:read,workspace:write,deployment:*,monitoring:read"),
        DEVELOPER("deployment:read,deployment:write,sql:*,monitoring:read"),
        VIEWER("deployment:read,monitoring:read,sql:read");
        
        private final String permissions;
        
        WorkspaceRole(String permissions) {
            this.permissions = permissions;
        }
        
        public String getPermissions() {
            return permissions;
        }
    }
}