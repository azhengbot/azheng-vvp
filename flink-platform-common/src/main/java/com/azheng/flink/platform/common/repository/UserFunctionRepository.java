package com.azheng.flink.platform.common.repository;

import com.azheng.flink.platform.common.entity.UserFunction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 用户定义函数仓库接口
 * 需求：1.4, 7.4
 */
@Repository
public interface UserFunctionRepository extends JpaRepository<UserFunction, String> {
    
    /**
     * 根据目录ID查找用户定义函数
     */
    List<UserFunction> findByCatalogId(String catalogId);
    
    /**
     * 根据目录ID查找用户定义函数（分页）
     */
    Page<UserFunction> findByCatalogId(String catalogId, Pageable pageable);
    
    /**
     * 根据名称搜索用户定义函数
     */
    @Query("SELECT uf FROM UserFunction uf WHERE " +
           "uf.catalogId = :catalogId AND " +
           "LOWER(uf.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<UserFunction> searchByNameInCatalog(@Param("catalogId") String catalogId,
                                           @Param("keyword") String keyword, 
                                           Pageable pageable);
    
    /**
     * 根据类名搜索用户定义函数
     */
    @Query("SELECT uf FROM UserFunction uf WHERE " +
           "uf.catalogId = :catalogId AND " +
           "LOWER(uf.className) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<UserFunction> searchByClassNameInCatalog(@Param("catalogId") String catalogId,
                                                 @Param("keyword") String keyword, 
                                                 Pageable pageable);
    
    /**
     * 根据名称或类名搜索用户定义函数
     */
    @Query("SELECT uf FROM UserFunction uf WHERE " +
           "uf.catalogId = :catalogId AND " +
           "(LOWER(uf.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(uf.className) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<UserFunction> searchByNameOrClassNameInCatalog(@Param("catalogId") String catalogId,
                                                       @Param("keyword") String keyword, 
                                                       Pageable pageable);
    
    /**
     * 根据JAR路径查找用户定义函数
     */
    List<UserFunction> findByJarPath(String jarPath);
    
    /**
     * 统计目录的用户定义函数数量
     */
    @Query("SELECT COUNT(uf) FROM UserFunction uf WHERE uf.catalogId = :catalogId")
    long countByCatalogId(@Param("catalogId") String catalogId);
    
    /**
     * 查找最近创建的用户定义函数
     */
    @Query("SELECT uf FROM UserFunction uf WHERE uf.catalogId = :catalogId ORDER BY uf.createdAt DESC")
    Page<UserFunction> findRecentlyCreatedInCatalog(@Param("catalogId") String catalogId, 
                                                   Pageable pageable);
    
    /**
     * 检查目录中是否存在指定名称的用户定义函数
     */
    boolean existsByCatalogIdAndName(String catalogId, String name);
    
    /**
     * 根据工作空间查找所有用户定义函数
     */
    @Query("SELECT uf FROM UserFunction uf JOIN uf.catalog c WHERE c.workspaceId = :workspaceId")
    List<UserFunction> findByWorkspaceId(@Param("workspaceId") String workspaceId);
}