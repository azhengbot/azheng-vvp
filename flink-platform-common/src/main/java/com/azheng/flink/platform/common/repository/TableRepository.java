package com.azheng.flink.platform.common.repository;

import com.azheng.flink.platform.common.entity.TableEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 表仓库接口
 * 需求：7.3
 */
@Repository
public interface TableRepository extends JpaRepository<TableEntity, String> {
    
    /**
     * 根据数据库ID查找表
     */
    List<TableEntity> findByDatabaseId(String databaseId);
    
    /**
     * 根据数据库ID查找表（分页）
     */
    Page<TableEntity> findByDatabaseId(String databaseId, Pageable pageable);
    
    /**
     * 根据名称搜索表
     */
    @Query("SELECT t FROM TableEntity t WHERE " +
           "t.databaseId = :databaseId AND " +
           "LOWER(t.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<TableEntity> searchByNameInDatabase(@Param("databaseId") String databaseId,
                                     @Param("keyword") String keyword, 
                                     Pageable pageable);
    
    /**
     * 统计数据库的表数量
     */
    @Query("SELECT COUNT(t) FROM TableEntity t WHERE t.databaseId = :databaseId")
    long countByDatabaseId(@Param("databaseId") String databaseId);
    
    /**
     * 查找最近创建的表
     */
    @Query("SELECT t FROM TableEntity t WHERE t.databaseId = :databaseId ORDER BY t.createdAt DESC")
    Page<TableEntity> findRecentlyCreatedInDatabase(@Param("databaseId") String databaseId, 
                                            Pageable pageable);
    
    /**
     * 检查数据库中是否存在指定名称的表
     */
    boolean existsByDatabaseIdAndName(String databaseId, String name);
    
    /**
     * 根据目录查找所有表
     */
    @Query("SELECT t FROM TableEntity t JOIN t.database d WHERE d.catalogId = :catalogId")
    List<TableEntity> findByCatalogId(@Param("catalogId") String catalogId);
    
    /**
     * 根据工作空间查找所有表
     */
    @Query("SELECT t FROM TableEntity t JOIN t.database d JOIN d.catalog c WHERE c.workspaceId = :workspaceId")
    List<TableEntity> findByWorkspaceId(@Param("workspaceId") String workspaceId);
}