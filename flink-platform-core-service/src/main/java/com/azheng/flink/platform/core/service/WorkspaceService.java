package com.azheng.flink.platform.core.service;

import com.azheng.flink.platform.common.entity.User;
import com.azheng.flink.platform.common.entity.UserWorkspace;
import com.azheng.flink.platform.common.entity.Workspace;
import com.azheng.flink.platform.common.repository.UserRepository;
import com.azheng.flink.platform.common.repository.UserWorkspaceRepository;
import com.azheng.flink.platform.common.repository.WorkspaceRepository;
import com.azheng.flink.platform.core.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 工作空间服务
 * 需求：14.1, 14.3, 19.1, 19.2
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WorkspaceService {
    
    private final WorkspaceRepository workspaceRepository;
    private final UserWorkspaceRepository userWorkspaceRepository;
    private final UserRepository userRepository;
    
    /**
     * 创建工作空间
     */
    @Transactional
    public WorkspaceResponse createWorkspace(CreateWorkspaceRequest request, String creatorUserId) {
        log.info("Creating workspace: {} by user: {}", request.getName(), creatorUserId);
        
        // 检查工作空间名称是否已存在
        if (workspaceRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException("工作空间名称已存在: " + request.getName());
        }
        
        // 创建工作空间
        Workspace workspace = Workspace.builder()
                .name(request.getName())
                .description(request.getDescription())
                .resourceQuota(request.getResourceQuota())
                .build();
        
        workspace = workspaceRepository.save(workspace);
        
        // 将创建者添加为工作空间所有者
        UserWorkspace userWorkspace = UserWorkspace.builder()
                .userId(creatorUserId)
                .workspaceId(workspace.getId())
                .role(UserWorkspace.WorkspaceRole.OWNER)
                .build();
        
        userWorkspaceRepository.save(userWorkspace);
        
        log.info("Created workspace: {} with id: {}", workspace.getName(), workspace.getId());
        
        return convertToWorkspaceResponse(workspace);
    }
    
    /**
     * 获取工作空间详情
     */
    @Transactional(readOnly = true)
    public WorkspaceResponse getWorkspace(String workspaceId) {
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new IllegalArgumentException("工作空间不存在: " + workspaceId));
        
        return convertToWorkspaceResponse(workspace);
    }
    
    /**
     * 获取用户的工作空间列表
     */
    @Transactional(readOnly = true)
    public List<WorkspaceResponse> getUserWorkspaces(String userId) {
        List<Workspace> workspaces = workspaceRepository.findByUserId(userId);
        return workspaces.stream()
                .map(this::convertToWorkspaceResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * 搜索工作空间
     */
    @Transactional(readOnly = true)
    public Page<WorkspaceResponse> searchWorkspaces(String keyword, Pageable pageable) {
        Page<Workspace> workspaces = workspaceRepository.searchByName(keyword, pageable);
        return workspaces.map(this::convertToWorkspaceResponse);
    }
    
    /**
     * 更新工作空间
     */
    @Transactional
    public WorkspaceResponse updateWorkspace(String workspaceId, UpdateWorkspaceRequest request) {
        log.info("Updating workspace: {}", workspaceId);
        
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new IllegalArgumentException("工作空间不存在: " + workspaceId));
        
        // 检查名称是否已被其他工作空间使用
        if (request.getName() != null && !request.getName().equals(workspace.getName())) {
            if (workspaceRepository.existsByName(request.getName())) {
                throw new IllegalArgumentException("工作空间名称已存在: " + request.getName());
            }
            workspace.setName(request.getName());
        }
        
        if (request.getDescription() != null) {
            workspace.setDescription(request.getDescription());
        }
        
        if (request.getResourceQuota() != null) {
            workspace.setResourceQuota(request.getResourceQuota());
        }
        
        workspace = workspaceRepository.save(workspace);
        
        log.info("Updated workspace: {}", workspace.getId());
        
        return convertToWorkspaceResponse(workspace);
    }
    
    /**
     * 删除工作空间
     */
    @Transactional
    public void deleteWorkspace(String workspaceId) {
        log.info("Deleting workspace: {}", workspaceId);
        
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new IllegalArgumentException("工作空间不存在: " + workspaceId));
        
        workspaceRepository.delete(workspace);
        
        log.info("Deleted workspace: {}", workspaceId);
    }
    
    /**
     * 添加用户到工作空间
     */
    @Transactional
    public void addUserToWorkspace(String workspaceId, AddUserToWorkspaceRequest request) {
        log.info("Adding user {} to workspace {} with role {}", 
                request.getUserId(), workspaceId, request.getRole());
        
        // 验证工作空间存在
        if (!workspaceRepository.existsById(workspaceId)) {
            throw new IllegalArgumentException("工作空间不存在: " + workspaceId);
        }
        
        // 验证用户存在
        if (!userRepository.existsById(request.getUserId())) {
            throw new IllegalArgumentException("用户不存在: " + request.getUserId());
        }
        
        // 检查用户是否已在工作空间中
        if (userWorkspaceRepository.existsByUserIdAndWorkspaceId(request.getUserId(), workspaceId)) {
            throw new IllegalArgumentException("用户已在工作空间中");
        }
        
        UserWorkspace userWorkspace = UserWorkspace.builder()
                .userId(request.getUserId())
                .workspaceId(workspaceId)
                .role(request.getRole())
                .permissions(request.getPermissions())
                .build();
        
        userWorkspaceRepository.save(userWorkspace);
        
        log.info("Added user {} to workspace {}", request.getUserId(), workspaceId);
    }
    
    /**
     * 从工作空间移除用户
     */
    @Transactional
    public void removeUserFromWorkspace(String workspaceId, String userId) {
        log.info("Removing user {} from workspace {}", userId, workspaceId);
        
        UserWorkspace userWorkspace = userWorkspaceRepository.findByUserIdAndWorkspaceId(userId, workspaceId)
                .orElseThrow(() -> new IllegalArgumentException("用户不在工作空间中"));
        
        // 检查是否为最后一个所有者
        if (userWorkspace.getRole() == UserWorkspace.WorkspaceRole.OWNER) {
            List<UserWorkspace> owners = userWorkspaceRepository.findOwnersByWorkspaceId(workspaceId);
            if (owners.size() <= 1) {
                throw new IllegalArgumentException("不能移除最后一个工作空间所有者");
            }
        }
        
        userWorkspaceRepository.delete(userWorkspace);
        
        log.info("Removed user {} from workspace {}", userId, workspaceId);
    }
    
    /**
     * 获取工作空间用户列表
     */
    @Transactional(readOnly = true)
    public List<WorkspaceUserResponse> getWorkspaceUsers(String workspaceId) {
        List<UserWorkspace> userWorkspaces = userWorkspaceRepository.findByWorkspaceId(workspaceId);
        
        return userWorkspaces.stream()
                .map(this::convertToWorkspaceUserResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * 更新用户在工作空间中的角色
     */
    @Transactional
    public void updateUserRole(String workspaceId, String userId, UserWorkspace.WorkspaceRole newRole) {
        log.info("Updating user {} role in workspace {} to {}", userId, workspaceId, newRole);
        
        UserWorkspace userWorkspace = userWorkspaceRepository.findByUserIdAndWorkspaceId(userId, workspaceId)
                .orElseThrow(() -> new IllegalArgumentException("用户不在工作空间中"));
        
        // 如果要将所有者降级，检查是否为最后一个所有者
        if (userWorkspace.getRole() == UserWorkspace.WorkspaceRole.OWNER && newRole != UserWorkspace.WorkspaceRole.OWNER) {
            List<UserWorkspace> owners = userWorkspaceRepository.findOwnersByWorkspaceId(workspaceId);
            if (owners.size() <= 1) {
                throw new IllegalArgumentException("不能降级最后一个工作空间所有者");
            }
        }
        
        userWorkspace.setRole(newRole);
        userWorkspaceRepository.save(userWorkspace);
        
        log.info("Updated user {} role in workspace {} to {}", userId, workspaceId, newRole);
    }
    
    private WorkspaceResponse convertToWorkspaceResponse(Workspace workspace) {
        long userCount = userWorkspaceRepository.countByWorkspaceId(workspace.getId());
        long deploymentCount = workspace.getDeployments() != null ? workspace.getDeployments().size() : 0;
        
        return WorkspaceResponse.builder()
                .id(workspace.getId())
                .name(workspace.getName())
                .description(workspace.getDescription())
                .resourceQuota(workspace.getResourceQuota())
                .userCount(userCount)
                .deploymentCount(deploymentCount)
                .createdAt(workspace.getCreatedAt())
                .updatedAt(workspace.getUpdatedAt())
                .build();
    }
    
    private WorkspaceUserResponse convertToWorkspaceUserResponse(UserWorkspace userWorkspace) {
        User user = userWorkspace.getUser();
        if (user == null) {
            // 如果关联的用户信息没有加载，手动查询
            user = userRepository.findById(userWorkspace.getUserId()).orElse(null);
        }
        
        return WorkspaceUserResponse.builder()
                .userId(userWorkspace.getUserId())
                .username(user != null ? user.getUsername() : null)
                .email(user != null ? user.getEmail() : null)
                .role(userWorkspace.getRole())
                .permissions(userWorkspace.getPermissions())
                .joinedAt(userWorkspace.getJoinedAt())
                .build();
    }
}