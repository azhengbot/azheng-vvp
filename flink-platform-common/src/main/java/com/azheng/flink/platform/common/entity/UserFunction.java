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
 * 用户定义函数实体
 * 需求：1.4, 7.4
 */
@Entity
@Table(name = "user_functions")
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserFunction {
    
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid2")
    @Column(name = "id", length = 36)
    private String id;
    
    @NotBlank(message = "目录ID不能为空")
    @Column(name = "catalog_id", nullable = false, length = 36)
    private String catalogId;
    
    @NotBlank(message = "函数名称不能为空")
    @Size(min = 1, max = 255, message = "函数名称长度必须在1-255字符之间")
    @Column(name = "name", nullable = false)
    private String name;
    
    @NotBlank(message = "类名不能为空")
    @Size(max = 500, message = "类名长度不能超过500字符")
    @Column(name = "class_name", nullable = false, length = 500)
    private String className;
    
    @Size(max = 1000, message = "JAR路径长度不能超过1000字符")
    @Column(name = "jar_path", length = 1000)
    private String jarPath;
    
    @Column(name = "properties", columnDefinition = "jsonb")
    @Convert(converter = JsonConverter.class)
    private Map<String, Object> properties;
    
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