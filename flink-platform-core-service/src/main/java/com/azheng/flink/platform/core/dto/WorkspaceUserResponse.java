package com.azheng.flink.platform.core.dto;

import com.azheng.flink.platform.common.entity.UserWorkspace;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

/**
 * 工作空间用户响应DTO
 * 需求：14.3, 19.1, 19.2
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkspaceUserResponse {
    
    private String userId;
    private String username;
    private String email;
    private UserWorkspace.WorkspaceRole role;
    private Map<String, Object> permissions;
    private Instant joinedAt;
}