package com.azheng.flink.platform.common.repository;

import com.azheng.flink.platform.common.entity.UserWorkspace;
import com.azheng.flink.platform.common.entity.UserWorkspaceId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 用户工作空间关联仓库接口
 * 需求：13.2, 14.2, 19.1, 19.2
 */
@Repository
public interface UserWorkspaceRepository extends JpaRepository<UserWorkspace, UserWorkspaceId> {
    
    /**
     * 查找用户在工作空间中的角色
     */
    Optional<UserWorkspace> findByUserIdAndWorkspaceId(String userId, String workspaceId);
    
    /**
     * 查找用户的所有工作空间关联
     */
    List<UserWorkspace> findByUserId(String userId);
    
    /**
     * 查找工作空间的所有用户关联
     */
    List<UserWorkspace> findByWorkspaceId(String workspaceId);
    
    /**
     * 根据角色查找工作空间的用户
     */
    List<UserWorkspace> findByWorkspaceIdAndRole(String workspaceId, UserWorkspace.WorkspaceRole role);
    
    /**
     * 检查用户是否属于工作空间
     */
    boolean existsByUserIdAndWorkspaceId(String userId, String workspaceId);
    
    /**
     * 统计工作空间的用户数量
     */
    @Query("SELECT COUNT(uw) FROM UserWorkspace uw WHERE uw.workspaceId = :workspaceId")
    long countByWorkspaceId(@Param("workspaceId") String workspaceId);
    
    /**
     * 统计用户的工作空间数量
     */
    @Query("SELECT COUNT(uw) FROM UserWorkspace uw WHERE uw.userId = :userId")
    long countByUserId(@Param("userId") String userId);
    
    /**
     * 查找工作空间的所有者
     */
    @Query("SELECT uw FROM UserWorkspace uw WHERE uw.workspaceId = :workspaceId AND uw.role = 'OWNER'")
    List<UserWorkspace> findOwnersByWorkspaceId(@Param("workspaceId") String workspaceId);
}