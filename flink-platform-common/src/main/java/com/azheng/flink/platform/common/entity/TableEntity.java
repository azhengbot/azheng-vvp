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
 * 表实体
 * 需求：7.3
 */
@Entity
@Table(name = "tables")
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TableEntity {
    
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid2")
    @Column(name = "id", length = 36)
    private String id;
    
    @NotBlank(message = "数据库ID不能为空")
    @Column(name = "database_id", nullable = false, length = 36)
    private String databaseId;
    
    @NotBlank(message = "表名称不能为空")
    @Size(min = 1, max = 255, message = "表名称长度必须在1-255字符之间")
    @Column(name = "name", nullable = false)
    private String name;
    
    @Column(name = "schema", columnDefinition = "jsonb")
    @Convert(converter = JsonConverter.class)
    private Map<String, Object> schema;
    
    @Column(name = "properties", columnDefinition = "jsonb")
    @Convert(converter = JsonConverter.class)
    private Map<String, Object> properties;
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    
    // 关联实体
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "database_id", insertable = false, updatable = false)
    private Database database;
    
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}