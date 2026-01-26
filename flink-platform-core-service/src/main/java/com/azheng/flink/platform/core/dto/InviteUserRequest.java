package com.azheng.flink.platform.core.dto;

import com.azheng.flink.platform.common.entity.UserWorkspace;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 邀请用户请求DTO
 * 需求：19.2
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InviteUserRequest {
    
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String email;
    
    @NotBlank(message = "工作空间ID不能为空")
    private String workspaceId;
    
    @NotNull(message = "角色不能为空")
    private UserWorkspace.WorkspaceRole role;
    
    private Map<String, Object> permissions;
    
    private String message; // 邀请消息
}