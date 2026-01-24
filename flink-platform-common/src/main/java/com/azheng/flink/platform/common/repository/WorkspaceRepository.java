package com.azheng.flink.platform.common.repository;

import com.azheng.flink.platform.common.entity.Workspace;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 工作空间仓库接口
 * 需求：14.1, 14.3
 */
@Repository
public interface WorkspaceRepository extends JpaRepository<Workspace, String> {
    
    /**
     * 根据名称查找工作空间
     */
    Optional<Workspace> findByName(String name);
    
    /**
     * 检查工作空间名称是否存在
     */
    boolean existsByName(String name);
    
    /**
     * 根据名称搜索工作空间（分页）
     */
    @Query("SELECT w FROM Workspace w WHERE LOWER(w.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Workspace> searchByName(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 查找用户所属的工作空间
     */
    @Query("SELECT w FROM Workspace w JOIN w.users uw WHERE uw.userId = :userId")
    List<Workspace> findByUserId(@Param("userId") String userId);
    
    /**
     * 查找用户在指定角色下的工作空间
     */
    @Query("SELECT w FROM Workspace w JOIN w.users uw WHERE uw.userId = :userId AND uw.role = :role")
    List<Workspace> findByUserIdAndRole(@Param("userId") String userId, @Param("role") String role);
    
    /**
     * 统计工作空间数量
     */
    @Query("SELECT COUNT(w) FROM Workspace w")
    long countWorkspaces();
    
    /**
     * 查找最近创建的工作空间
     */
    @Query("SELECT w FROM Workspace w ORDER BY w.createdAt DESC")
    Page<Workspace> findRecentWorkspaces(Pageable pageable);
}