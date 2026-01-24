package com.azheng.flink.platform.common.repository;

import com.azheng.flink.platform.common.entity.Connector;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 连接器仓库接口
 * 需求：8.1, 8.2, 8.4, 8.6, 8.7, 8.8, 8.9, 8.10, 8.11
 */
@Repository
public interface ConnectorRepository extends JpaRepository<Connector, String> {
    
    /**
     * 根据目录ID查找连接器
     */
    List<Connector> findByCatalogId(String catalogId);
    
    /**
     * 根据目录ID查找连接器（分页）
     */
    Page<Connector> findByCatalogId(String catalogId, Pageable pageable);
    
    /**
     * 根据类型查找连接器
     */
    List<Connector> findByType(String type);
    
    /**
     * 根据目录ID和类型查找连接器
     */
    List<Connector> findByCatalogIdAndType(String catalogId, String type);
    
    /**
     * 根据名称搜索连接器
     */
    @Query("SELECT c FROM Connector c WHERE " +
           "c.catalogId = :catalogId AND " +
           "LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Connector> searchByNameInCatalog(@Param("catalogId") String catalogId,
                                        @Param("keyword") String keyword, 
                                        Pageable pageable);
    
    /**
     * 根据类型搜索连接器
     */
    @Query("SELECT c FROM Connector c WHERE " +
           "c.catalogId = :catalogId AND " +
           "LOWER(c.type) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Connector> searchByTypeInCatalog(@Param("catalogId") String catalogId,
                                        @Param("keyword") String keyword, 
                                        Pageable pageable);
    
    /**
     * 根据名称或类型搜索连接器
     */
    @Query("SELECT c FROM Connector c WHERE " +
           "c.catalogId = :catalogId AND " +
           "(LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.type) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Connector> searchByNameOrTypeInCatalog(@Param("catalogId") String catalogId,
                                              @Param("keyword") String keyword, 
                                              Pageable pageable);
    
    /**
     * 统计目录的连接器数量
     */
    @Query("SELECT COUNT(c) FROM Connector c WHERE c.catalogId = :catalogId")
    long countByCatalogId(@Param("catalogId") String catalogId);
    
    /**
     * 统计各类型的连接器数量
     */
    @Query("SELECT c.type, COUNT(c) FROM Connector c WHERE c.catalogId = :catalogId GROUP BY c.type")
    List<Object[]> countByTypeInCatalog(@Param("catalogId") String catalogId);
    
    /**
     * 查找最近创建的连接器
     */
    @Query("SELECT c FROM Connector c WHERE c.catalogId = :catalogId ORDER BY c.createdAt DESC")
    Page<Connector> findRecentlyCreatedInCatalog(@Param("catalogId") String catalogId, 
                                               Pageable pageable);
    
    /**
     * 检查目录中是否存在指定名称的连接器
     */
    boolean existsByCatalogIdAndName(String catalogId, String name);
    
    /**
     * 根据工作空间查找所有连接器
     */
    @Query("SELECT c FROM Connector c JOIN c.catalog cat WHERE cat.workspaceId = :workspaceId")
    List<Connector> findByWorkspaceId(@Param("workspaceId") String workspaceId);
}