package com.azheng.flink.platform.core.controller;

import com.azheng.flink.platform.common.dto.ApiResponse;
import com.azheng.flink.platform.common.entity.UserWorkspace;
import com.azheng.flink.platform.core.dto.*;
import com.azheng.flink.platform.core.service.WorkspaceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 工作空间管理控制器
 * 需求：14.1, 14.3, 19.1, 19.2
 */
@RestController
@RequestMapping("/api/v1/workspaces")
@RequiredArgsConstructor
@Slf4j
public class WorkspaceController {
    
    private final WorkspaceService workspaceService;
    
    /**
     * 创建工作空间
     */
    @PostMapping
    public ResponseEntity<ApiResponse<WorkspaceResponse>> createWorkspace(
            @Valid @RequestBody CreateWorkspaceRequest request,
            @RequestHeader("X-User-Id") String userId) {
        
        try {
            WorkspaceResponse workspace = workspaceService.createWorkspace(request, userId);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(workspace, "工作空间创建成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("VALIDATION_ERROR", e.getMessage()));
        } catch (Exception e) {
            log.error("Failed to create workspace", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("INTERNAL_ERROR", "创建工作空间失败"));
        }
    }
    
    /**
     * 获取工作空间详情
     */
    @GetMapping("/{workspaceId}")
    public ResponseEntity<ApiResponse<WorkspaceResponse>> getWorkspace(@PathVariable String workspaceId) {
        try {
            WorkspaceResponse workspace = workspaceService.getWorkspace(workspaceId);
            return ResponseEntity.ok(ApiResponse.success(workspace));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("NOT_FOUND", e.getMessage()));
        } catch (Exception e) {
            log.error("Failed to get workspace: {}", workspaceId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("INTERNAL_ERROR", "获取工作空间失败"));
        }
    }
    
    /**
     * 获取用户的工作空间列表
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<WorkspaceResponse>>> getUserWorkspaces(
            @RequestHeader("X-User-Id") String userId) {
        
        try {
            List<WorkspaceResponse> workspaces = workspaceService.getUserWorkspaces(userId);
            return ResponseEntity.ok(ApiResponse.success(workspaces));
        } catch (Exception e) {
            log.error("Failed to get user workspaces for user: {}", userId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("INTERNAL_ERROR", "获取工作空间列表失败"));
        }
    }
    
    /**
     * 搜索工作空间
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<WorkspaceResponse>>> searchWorkspaces(
            @RequestParam(required = false, defaultValue = "") String keyword,
            @PageableDefault(size = 20) Pageable pageable) {
        
        try {
            Page<WorkspaceResponse> workspaces = workspaceService.searchWorkspaces(keyword, pageable);
            return ResponseEntity.ok(ApiResponse.success(workspaces));
        } catch (Exception e) {
            log.error("Failed to search workspaces with keyword: {}", keyword, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("INTERNAL_ERROR", "搜索工作空间失败"));
        }
    }
    
    /**
     * 更新工作空间
     */
    @PutMapping("/{workspaceId}")
    public ResponseEntity<ApiResponse<WorkspaceResponse>> updateWorkspace(
            @PathVariable String workspaceId,
            @Valid @RequestBody UpdateWorkspaceRequest request) {
        
        try {
            WorkspaceResponse workspace = workspaceService.updateWorkspace(workspaceId, request);
            return ResponseEntity.ok(ApiResponse.success(workspace, "工作空间更新成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("VALIDATION_ERROR", e.getMessage()));
        } catch (Exception e) {
            log.error("Failed to update workspace: {}", workspaceId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("INTERNAL_ERROR", "更新工作空间失败"));
        }
    }
    
    /**
     * 删除工作空间
     */
    @DeleteMapping("/{workspaceId}")
    public ResponseEntity<ApiResponse<Void>> deleteWorkspace(@PathVariable String workspaceId) {
        try {
            workspaceService.deleteWorkspace(workspaceId);
            return ResponseEntity.ok(ApiResponse.success(null, "工作空间删除成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("NOT_FOUND", e.getMessage()));
        } catch (Exception e) {
            log.error("Failed to delete workspace: {}", workspaceId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("INTERNAL_ERROR", "删除工作空间失败"));
        }
    }
    
    /**
     * 添加用户到工作空间
     */
    @PostMapping("/{workspaceId}/users")
    public ResponseEntity<ApiResponse<Void>> addUserToWorkspace(
            @PathVariable String workspaceId,
            @Valid @RequestBody AddUserToWorkspaceRequest request) {
        
        try {
            workspaceService.addUserToWorkspace(workspaceId, request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(null, "用户添加成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("VALIDATION_ERROR", e.getMessage()));
        } catch (Exception e) {
            log.error("Failed to add user to workspace: {}", workspaceId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("INTERNAL_ERROR", "添加用户失败"));
        }
    }
    
    /**
     * 从工作空间移除用户
     */
    @DeleteMapping("/{workspaceId}/users/{userId}")
    public ResponseEntity<ApiResponse<Void>> removeUserFromWorkspace(
            @PathVariable String workspaceId,
            @PathVariable String userId) {
        
        try {
            workspaceService.removeUserFromWorkspace(workspaceId, userId);
            return ResponseEntity.ok(ApiResponse.success(null, "用户移除成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("VALIDATION_ERROR", e.getMessage()));
        } catch (Exception e) {
            log.error("Failed to remove user from workspace: {}", workspaceId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("INTERNAL_ERROR", "移除用户失败"));
        }
    }
    
    /**
     * 获取工作空间用户列表
     */
    @GetMapping("/{workspaceId}/users")
    public ResponseEntity<ApiResponse<List<WorkspaceUserResponse>>> getWorkspaceUsers(
            @PathVariable String workspaceId) {
        
        try {
            List<WorkspaceUserResponse> users = workspaceService.getWorkspaceUsers(workspaceId);
            return ResponseEntity.ok(ApiResponse.success(users));
        } catch (Exception e) {
            log.error("Failed to get workspace users: {}", workspaceId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("INTERNAL_ERROR", "获取用户列表失败"));
        }
    }
    
    /**
     * 更新用户在工作空间中的角色
     */
    @PutMapping("/{workspaceId}/users/{userId}/role")
    public ResponseEntity<ApiResponse<Void>> updateUserRole(
            @PathVariable String workspaceId,
            @PathVariable String userId,
            @RequestParam UserWorkspace.WorkspaceRole role) {
        
        try {
            workspaceService.updateUserRole(workspaceId, userId, role);
            return ResponseEntity.ok(ApiResponse.success(null, "用户角色更新成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("VALIDATION_ERROR", e.getMessage()));
        } catch (Exception e) {
            log.error("Failed to update user role in workspace: {}", workspaceId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("INTERNAL_ERROR", "更新用户角色失败"));
        }
    }
}