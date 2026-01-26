package com.azheng.flink.platform.core.dto;

import com.azheng.flink.platform.common.entity.UserWorkspace;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 添加用户到工作空间请求DTO
 * 需求：14.3, 19.1, 19.2
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddUserToWorkspaceRequest {
    
    @NotBlank(message = "用户ID不能为空")
    private String userId;
    
    @NotNull(message = "角色不能为空")
    private UserWorkspace.WorkspaceRole role;
    
    private Map<String, Object> permissions;
}