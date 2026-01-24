package com.azheng.flink.platform.common.repository;

import com.azheng.flink.platform.common.entity.Catalog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 目录仓库接口
 * 需求：7.1, 7.2, 7.3
 */
@Repository
public interface CatalogRepository extends JpaRepository<Catalog, String> {
    
    /**
     * 根据工作空间ID查找目录
     */
    List<Catalog> findByWorkspaceId(String workspaceId);
    
    /**
     * 根据工作空间ID查找目录（分页）
     */
    Page<Catalog> findByWorkspaceId(String workspaceId, Pageable pageable);
    
    /**
     * 根据类型查找目录
     */
    List<Catalog> findByType(String type);
    
    /**
     * 根据工作空间ID和类型查找目录
     */
    List<Catalog> findByWorkspaceIdAndType(String workspaceId, String type);
    
    /**
     * 根据名称搜索目录
     */
    @Query("SELECT c FROM Catalog c WHERE " +
           "c.workspaceId = :workspaceId AND " +
           "LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Catalog> searchByNameInWorkspace(@Param("workspaceId") String workspaceId,
                                        @Param("keyword") String keyword, 
                                        Pageable pageable);
    
    /**
     * 统计工作空间的目录数量
     */
    @Query("SELECT COUNT(c) FROM Catalog c WHERE c.workspaceId = :workspaceId")
    long countByWorkspaceId(@Param("workspaceId") String workspaceId);
    
    /**
     * 统计各类型的目录数量
     */
    @Query("SELECT c.type, COUNT(c) FROM Catalog c WHERE c.workspaceId = :workspaceId GROUP BY c.type")
    List<Object[]> countByTypeInWorkspace(@Param("workspaceId") String workspaceId);
    
    /**
     * 查找最近创建的目录
     */
    @Query("SELECT c FROM Catalog c WHERE c.workspaceId = :workspaceId ORDER BY c.createdAt DESC")
    Page<Catalog> findRecentlyCreatedInWorkspace(@Param("workspaceId") String workspaceId, 
                                                Pageable pageable);
    
    /**
     * 检查工作空间中是否存在指定名称的目录
     */
    boolean existsByWorkspaceIdAndName(String workspaceId, String name);
}