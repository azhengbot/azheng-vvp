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
import java.util.Map;

/**
 * 连接器实体
 * 需求：8.1, 8.2, 8.4, 8.6, 8.7, 8.8, 8.9, 8.10, 8.11
 */
@Entity
@Table(name = "connectors")
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Connector {
    
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid2")
    @Column(name = "id", length = 36)
    private String id;
    
    @NotBlank(message = "目录ID不能为空")
    @Column(name = "catalog_id", nullable = false, length = 36)
    private String catalogId;
    
    @NotBlank(message = "连接器名称不能为空")
    @Size(min = 1, max = 255, message = "连接器名称长度必须在1-255字符之间")
    @Column(name = "name", nullable = false)
    private String name;
    
    @NotBlank(message = "连接器类型不能为空")
    @Size(max = 100, message = "连接器类型长度不能超过100字符")
    @Column(name = "type", nullable = false, length = 100)
    private String type;
    
    @Column(name = "configuration", columnDefinition = "jsonb")
    @Convert(converter = JsonConverter.class)
    private Map<String, Object> configuration;
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    
    // 关联实体
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "catalog_id", insertable = false, updatable = false)
    private Catalog catalog;
    
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}