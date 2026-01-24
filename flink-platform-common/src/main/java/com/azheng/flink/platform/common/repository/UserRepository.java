package com.azheng.flink.platform.common.repository;

import com.azheng.flink.platform.common.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 用户仓库接口
 * 需求：19.1, 19.2
 */
@Repository
public interface UserRepository extends JpaRepository<User, String> {
    
    /**
     * 根据用户名查找用户
     */
    Optional<User> findByUsername(String username);
    
    /**
     * 根据邮箱查找用户
     */
    Optional<User> findByEmail(String email);
    
    /**
     * 检查用户名是否存在
     */
    boolean existsByUsername(String username);
    
    /**
     * 检查邮箱是否存在
     */
    boolean existsByEmail(String email);
    
    /**
     * 根据用户名或邮箱搜索用户（分页）
     */
    @Query("SELECT u FROM User u WHERE " +
           "LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<User> searchByUsernameOrEmail(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 查找工作空间中的用户
     */
    @Query("SELECT u FROM User u JOIN u.workspaces uw WHERE uw.workspaceId = :workspaceId")
    Page<User> findByWorkspaceId(@Param("workspaceId") String workspaceId, Pageable pageable);
    
    /**
     * 根据工作空间ID和角色查找用户
     */
    @Query("SELECT u FROM User u JOIN u.workspaces uw WHERE uw.workspaceId = :workspaceId AND uw.role = :role")
    Page<User> findByWorkspaceIdAndRole(@Param("workspaceId") String workspaceId, 
                                       @Param("role") String role, 
                                       Pageable pageable);
}