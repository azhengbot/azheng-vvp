package com.azheng.flink.platform.core.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 更新工作空间请求DTO
 * 需求：14.1
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateWorkspaceRequest {
    
    @Size(min = 1, max = 255, message = "工作空间名称长度必须在1-255字符之间")
    private String name;
    
    @Size(max = 1000, message = "描述长度不能超过1000字符")
    private String description;
    
    private Map<String, Object> resourceQuota;
}