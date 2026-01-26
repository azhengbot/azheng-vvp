package com.azheng.flink.platform.core.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * 用户响应DTO
 * 需求：19.1
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    
    private String id;
    private String username;
    private String email;
    private long workspaceCount;
    private long deploymentCount;
    private Instant createdAt;
    private Instant updatedAt;
}