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
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 目录实体
 * 需求：7.1, 7.2, 7.3
 */
@Entity
@Table(name = "catalogs")
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Catalog {
    
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid2")
    @Column(name = "id", length = 36)
    private String id;
    
    @NotBlank(message = "工作空间ID不能为空")
    @Column(name = "workspace_id", nullable = false, length = 36)
    private String workspaceId;
    
    @NotBlank(message = "目录名称不能为空")
    @Size(min = 1, max = 255, message = "目录名称长度必须在1-255字符之间")
    @Column(name = "name", nullable = false)
    private String name;
    
    @NotBlank(message = "目录类型不能为空")
    @Size(max = 50, message = "目录类型长度不能超过50字符")
    @Column(name = "type", nullable = false, length = 50)
    private String type;
    
    @Column(name = "configuration", columnDefinition = "jsonb")
    @Convert(converter = JsonConverter.class)
    private Map<String, Object> configuration;
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    
    // 关联实体
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workspace_id", insertable = false, updatable = false)
    private Workspace workspace;
    
    // 目录下的数据库
    @OneToMany(mappedBy = "catalog", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Database> databases = new HashSet<>();
    
    // 目录下的连接器
    @OneToMany(mappedBy = "catalog", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Connector> connectors = new HashSet<>();
    
    // 目录下的用户定义函数
    @OneToMany(mappedBy = "catalog", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<UserFunction> userFunctions = new HashSet<>();
    
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}