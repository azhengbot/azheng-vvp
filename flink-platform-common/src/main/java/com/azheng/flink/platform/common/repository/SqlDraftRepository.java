package com.azheng.flink.platform.common.repository;

import com.azheng.flink.platform.common.entity.SqlDraft;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * SQL草稿仓库接口
 * 需求：1.2
 */
@Repository
public interface SqlDraftRepository extends JpaRepository<SqlDraft, String> {
    
    /**
     * 根据工作空间ID查找SQL草稿
     */
    Page<SqlDraft> findByWorkspaceId(String workspaceId, Pageable pageable);
    
    /**
     * 根据创建者查找SQL草稿
     */
    Page<SqlDraft> findByCreatedBy(String createdBy, Pageable pageable);
    
    /**
     * 根据工作空间ID和创建者查找SQL草稿
     */
    Page<SqlDraft> findByWorkspaceIdAndCreatedBy(String workspaceId, String createdBy, Pageable pageable);
    
    /**
     * 根据会话集群ID查找SQL草稿
     */
    List<SqlDraft> findBySessionClusterId(String sessionClusterId);
    
    /**
     * 根据名称搜索SQL草稿
     */
    @Query("SELECT sd FROM SqlDraft sd WHERE " +
           "sd.workspaceId = :workspaceId AND " +
           "LOWER(sd.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<SqlDraft> searchByNameInWorkspace(@Param("workspaceId") String workspaceId,
                                         @Param("keyword") String keyword, 
                                         Pageable pageable);
    
    /**
     * 根据SQL内容搜索草稿
     */
    @Query("SELECT sd FROM SqlDraft sd WHERE " +
           "sd.workspaceId = :workspaceId AND " +
           "LOWER(sd.sqlContent) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<SqlDraft> searchBySqlContentInWorkspace(@Param("workspaceId") String workspaceId,
                                                @Param("keyword") String keyword, 
                                                Pageable pageable);
    
    /**
     * 根据名称或SQL内容搜索草稿
     */
    @Query("SELECT sd FROM SqlDraft sd WHERE " +
           "sd.workspaceId = :workspaceId AND " +
           "(LOWER(sd.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(sd.sqlContent) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<SqlDraft> searchByNameOrContentInWorkspace(@Param("workspaceId") String workspaceId,
                                                   @Param("keyword") String keyword, 
                                                   Pageable pageable);
    
    /**
     * 统计工作空间的SQL草稿数量
     */
    @Query("SELECT COUNT(sd) FROM SqlDraft sd WHERE sd.workspaceId = :workspaceId")
    long countByWorkspaceId(@Param("workspaceId") String workspaceId);
    
    /**
     * 统计用户的SQL草稿数量
     */
    @Query("SELECT COUNT(sd) FROM SqlDraft sd WHERE sd.createdBy = :userId")
    long countByCreatedBy(@Param("userId") String userId);
    
    /**
     * 查找最近更新的SQL草稿
     */
    @Query("SELECT sd FROM SqlDraft sd WHERE sd.workspaceId = :workspaceId ORDER BY sd.updatedAt DESC")
    Page<SqlDraft> findRecentlyUpdatedInWorkspace(@Param("workspaceId") String workspaceId, 
                                                 Pageable pageable);
    
    /**
     * 检查工作空间中是否存在指定名称的SQL草稿
     */
    boolean existsByWorkspaceIdAndName(String workspaceId, String name);
}