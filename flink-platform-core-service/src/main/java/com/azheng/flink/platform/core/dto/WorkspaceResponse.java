package com.azheng.flink.platform.core.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

/**
 * 工作空间响应DTO
 * 需求：14.1
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkspaceResponse {
    
    private String id;
    private String name;
    private String description;
    private Map<String, Object> resourceQuota;
    private long userCount;
    private long deploymentCount;
    private Instant createdAt;
    private Instant updatedAt;
}