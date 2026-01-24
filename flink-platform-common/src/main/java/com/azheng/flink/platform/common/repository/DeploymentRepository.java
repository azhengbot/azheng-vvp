package com.azheng.flink.platform.common.repository;

import com.azheng.flink.platform.common.entity.Deployment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

/**
 * 部署仓库接口
 * 需求：3.1, 3.2, 3.3, 3.5, 3.6, 3.7, 3.8
 */
@Repository
public interface DeploymentRepository extends JpaRepository<Deployment, String> {
    
    /**
     * 根据工作空间ID查找部署
     */
    Page<Deployment> findByWorkspaceId(String workspaceId, Pageable pageable);
    
    /**
     * 根据状态查找部署
     */
    Page<Deployment> findByStatus(Deployment.DeploymentStatus status, Pageable pageable);
    
    /**
     * 根据工作空间ID和状态查找部署
     */
    Page<Deployment> findByWorkspaceIdAndStatus(String workspaceId, 
                                               Deployment.DeploymentStatus status, 
                                               Pageable pageable);
    
    /**
     * 根据创建者查找部署
     */
    Page<Deployment> findByCreatedBy(String createdBy, Pageable pageable);
    
    /**
     * 根据部署类型查找部署
     */
    Page<Deployment> findByType(Deployment.DeploymentType type, Pageable pageable);
    
    /**
     * 根据名称搜索部署
     */
    @Query("SELECT d FROM Deployment d WHERE " +
           "d.workspaceId = :workspaceId AND " +
           "LOWER(d.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Deployment> searchByNameInWorkspace(@Param("workspaceId") String workspaceId,
                                           @Param("keyword") String keyword, 
                                           Pageable pageable);
    
    /**
     * 根据多个条件搜索部署
     */
    @Query("SELECT d FROM Deployment d WHERE " +
           "d.workspaceId = :workspaceId AND " +
           "(:name IS NULL OR LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:status IS NULL OR d.status = :status) AND " +
           "(:type IS NULL OR d.type = :type)")
    Page<Deployment> searchDeployments(@Param("workspaceId") String workspaceId,
                                     @Param("name") String name,
                                     @Param("status") Deployment.DeploymentStatus status,
                                     @Param("type") Deployment.DeploymentType type,
                                     Pageable pageable);
    
    /**
     * 统计工作空间的部署数量
     */
    @Query("SELECT COUNT(d) FROM Deployment d WHERE d.workspaceId = :workspaceId")
    long countByWorkspaceId(@Param("workspaceId") String workspaceId);
    
    /**
     * 统计各状态的部署数量
     */
    @Query("SELECT d.status, COUNT(d) FROM Deployment d WHERE d.workspaceId = :workspaceId GROUP BY d.status")
    List<Object[]> countByStatusInWorkspace(@Param("workspaceId") String workspaceId);
    
    /**
     * 查找运行中的部署
     */
    @Query("SELECT d FROM Deployment d WHERE d.status = 'RUNNING'")
    List<Deployment> findRunningDeployments();
    
    /**
     * 查找指定时间之后创建的部署
     */
    @Query("SELECT d FROM Deployment d WHERE d.createdAt >= :since")
    List<Deployment> findDeploymentsCreatedSince(@Param("since") Instant since);
    
    /**
     * 查找最近更新的部署
     */
    @Query("SELECT d FROM Deployment d WHERE d.workspaceId = :workspaceId ORDER BY d.updatedAt DESC")
    Page<Deployment> findRecentlyUpdatedInWorkspace(@Param("workspaceId") String workspaceId, 
                                                   Pageable pageable);
}