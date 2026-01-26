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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * 用户管理服务
 * 需求：19.1, 19.2
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    
    private final UserRepository userRepository;
    private final UserWorkspaceRepository userWorkspaceRepository;
    private final WorkspaceRepository workspaceRepository;
    private final PasswordEncoder passwordEncoder;
    
    /**
     * 创建用户
     */
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        log.info("Creating user: {}", request.getUsername());
        
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("用户名已存在: " + request.getUsername());
        }
        
        // 检查邮箱是否已存在
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("邮箱已存在: " + request.getEmail());
        }
        
        // 创建用户
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .build();
        
        user = userRepository.save(user);
        
        log.info("Created user: {} with id: {}", user.getUsername(), user.getId());
        
        return convertToUserResponse(user);
    }
    
    /**
     * 获取用户详情
     */
    @Transactional(readOnly = true)
    public UserResponse getUser(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在: " + userId));
        
        return convertToUserResponse(user);
    }
    
    /**
     * 根据用户名获取用户
     */
    @Transactional(readOnly = true)
    public UserResponse getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在: " + username));
        
        return convertToUserResponse(user);
    }
    
    /**
     * 根据邮箱获取用户
     */
    @Transactional(readOnly = true)
    public UserResponse getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在: " + email));
        
        return convertToUserResponse(user);
    }
    
    /**
     * 搜索用户
     */
    @Transactional(readOnly = true)
    public Page<UserResponse> searchUsers(String keyword, Pageable pageable) {
        Page<User> users = userRepository.searchByUsernameOrEmail(keyword, pageable);
        return users.map(this::convertToUserResponse);
    }
    
    /**
     * 获取所有用户
     */
    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsers(Pageable pageable) {
        Page<User> users = userRepository.findAll(pageable);
        return users.map(this::convertToUserResponse);
    }
    
    /**
     * 更新用户信息
     */
    @Transactional
    public UserResponse updateUser(String userId, UpdateUserRequest request) {
        log.info("Updating user: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在: " + userId));
        
        // 检查用户名是否已被其他用户使用
        if (request.getUsername() != null && !request.getUsername().equals(user.getUsername())) {
            if (userRepository.existsByUsername(request.getUsername())) {
                throw new IllegalArgumentException("用户名已存在: " + request.getUsername());
            }
            user.setUsername(request.getUsername());
        }
        
        // 检查邮箱是否已被其他用户使用
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new IllegalArgumentException("邮箱已存在: " + request.getEmail());
            }
            user.setEmail(request.getEmail());
        }
        
        user = userRepository.save(user);
        
        log.info("Updated user: {}", user.getId());
        
        return convertToUserResponse(user);
    }
    
    /**
     * 修改密码
     */
    @Transactional
    public void changePassword(String userId, ChangePasswordRequest request) {
        log.info("Changing password for user: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在: " + userId));
        
        // 验证当前密码
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("当前密码不正确");
        }
        
        // 更新密码
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        
        log.info("Changed password for user: {}", userId);
    }
    
    /**
     * 删除用户
     */
    @Transactional
    public void deleteUser(String userId) {
        log.info("Deleting user: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在: " + userId));
        
        // 检查用户是否为任何工作空间的唯一所有者
        for (UserWorkspace userWorkspace : user.getWorkspaces()) {
            if (userWorkspace.getRole() == UserWorkspace.WorkspaceRole.OWNER) {
                long ownerCount = userWorkspaceRepository.findOwnersByWorkspaceId(userWorkspace.getWorkspaceId()).size();
                if (ownerCount <= 1) {
                    throw new IllegalArgumentException("不能删除工作空间的唯一所有者，请先转移所有权或删除工作空间");
                }
            }
        }
        
        userRepository.delete(user);
        
        log.info("Deleted user: {}", userId);
    }
    
    /**
     * 邀请用户加入工作空间
     */
    @Transactional
    public void inviteUser(InviteUserRequest request) {
        log.info("Inviting user {} to workspace {}", request.getEmail(), request.getWorkspaceId());
        
        // 验证工作空间存在
        Workspace workspace = workspaceRepository.findById(request.getWorkspaceId())
                .orElseThrow(() -> new IllegalArgumentException("工作空间不存在: " + request.getWorkspaceId()));
        
        // 查找或创建用户
        Optional<User> existingUser = userRepository.findByEmail(request.getEmail());
        User user;
        
        if (existingUser.isPresent()) {
            user = existingUser.get();
            
            // 检查用户是否已在工作空间中
            if (userWorkspaceRepository.existsByUserIdAndWorkspaceId(user.getId(), request.getWorkspaceId())) {
                throw new IllegalArgumentException("用户已在工作空间中");
            }
        } else {
            // 创建新用户（邀请状态）
            // 在实际实现中，这里应该发送邀请邮件，用户接受邀请后再创建账户
            // 为了简化，这里直接创建用户
            String tempPassword = generateTempPassword();
            user = User.builder()
                    .username(extractUsernameFromEmail(request.getEmail()))
                    .email(request.getEmail())
                    .passwordHash(passwordEncoder.encode(tempPassword))
                    .build();
            
            user = userRepository.save(user);
            
            // TODO: 发送邀请邮件，包含临时密码
            log.info("Created new user for invitation: {} with temp password", user.getEmail());
        }
        
        // 添加用户到工作空间
        UserWorkspace userWorkspace = UserWorkspace.builder()
                .userId(user.getId())
                .workspaceId(request.getWorkspaceId())
                .role(request.getRole())
                .permissions(request.getPermissions())
                .build();
        
        userWorkspaceRepository.save(userWorkspace);
        
        // TODO: 发送邀请通知邮件
        
        log.info("Invited user {} to workspace {}", request.getEmail(), request.getWorkspaceId());
    }
    
    /**
     * 获取工作空间中的用户
     */
    @Transactional(readOnly = true)
    public Page<UserResponse> getWorkspaceUsers(String workspaceId, Pageable pageable) {
        Page<User> users = userRepository.findByWorkspaceId(workspaceId, pageable);
        return users.map(this::convertToUserResponse);
    }
    
    private UserResponse convertToUserResponse(User user) {
        long workspaceCount = userWorkspaceRepository.countByUserId(user.getId());
        long deploymentCount = user.getDeployments() != null ? user.getDeployments().size() : 0;
        
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .workspaceCount(workspaceCount)
                .deploymentCount(deploymentCount)
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
    
    private String generateTempPassword() {
        // 生成8位随机密码
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder password = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            password.append(chars.charAt((int) (Math.random() * chars.length())));
        }
        return password.toString();
    }
    
    private String extractUsernameFromEmail(String email) {
        return email.substring(0, email.indexOf('@'));
    }
}