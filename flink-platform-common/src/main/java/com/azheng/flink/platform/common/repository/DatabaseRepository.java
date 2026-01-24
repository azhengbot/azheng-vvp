package com.azheng.flink.platform.common.repository;

import com.azheng.flink.platform.common.entity.Database;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 数据库仓库接口
 * 需求：7.2
 */
@Repository
public interface DatabaseRepository extends JpaRepository<Database, String> {
    
    /**
     * 根据目录ID查找数据库
     */
    List<Database> findByCatalogId(String catalogId);
    
    /**
     * 根据目录ID查找数据库（分页）
     */
    Page<Database> findByCatalogId(String catalogId, Pageable pageable);
    
    /**
     * 根据名称搜索数据库
     */
    @Query("SELECT d FROM Database d WHERE " +
           "d.catalogId = :catalogId AND " +
           "LOWER(d.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Database> searchByNameInCatalog(@Param("catalogId") String catalogId,
                                       @Param("keyword") String keyword, 
                                       Pageable pageable);
    
    /**
     * 统计目录的数据库数量
     */
    @Query("SELECT COUNT(d) FROM Database d WHERE d.catalogId = :catalogId")
    long countByCatalogId(@Param("catalogId") String catalogId);
    
    /**
     * 查找最近创建的数据库
     */
    @Query("SELECT d FROM Database d WHERE d.catalogId = :catalogId ORDER BY d.createdAt DESC")
    Page<Database> findRecentlyCreatedInCatalog(@Param("catalogId") String catalogId, 
                                              Pageable pageable);
    
    /**
     * 检查目录中是否存在指定名称的数据库
     */
    boolean existsByCatalogIdAndName(String catalogId, String name);
    
    /**
     * 根据工作空间查找所有数据库
     */
    @Query("SELECT d FROM Database d JOIN d.catalog c WHERE c.workspaceId = :workspaceId")
    List<Database> findByWorkspaceId(@Param("workspaceId") String workspaceId);
}