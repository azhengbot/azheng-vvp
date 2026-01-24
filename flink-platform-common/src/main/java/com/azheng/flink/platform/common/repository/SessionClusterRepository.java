package com.azheng.flink.platform.common.repository;

import com.azheng.flink.platform.common.entity.SessionCluster;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

/**
 * 会话集群仓库接口
 * 需求：2.1, 2.2, 2.5, 2.6, 2.7
 */
@Repository
public interface SessionClusterRepository extends JpaRepository<SessionCluster, String> {
    
    /**
     * 根据工作空间ID查找会话集群
     */
    Page<SessionCluster> findByWorkspaceId(String workspaceId, Pageable pageable);
    
    /**
     * 根据状态查找会话集群
     */
    List<SessionCluster> findByStatus(SessionCluster.SessionClusterStatus status);
    
    /**
     * 根据工作空间ID和状态查找会话集群
     */
    List<SessionCluster> findByWorkspaceIdAndStatus(String workspaceId, 
                                                   SessionCluster.SessionClusterStatus status);
    
    /**
     * 根据名称搜索会话集群
     */
    @Query("SELECT sc FROM SessionCluster sc WHERE " +
           "sc.workspaceId = :workspaceId AND " +
           "LOWER(sc.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<SessionCluster> searchByNameInWorkspace(@Param("workspaceId") String workspaceId,
                                               @Param("keyword") String keyword, 
                                               Pageable pageable);
    
    /**
     * 查找运行中的会话集群
     */
    @Query("SELECT sc FROM SessionCluster sc WHERE sc.status = 'RUNNING'")
    List<SessionCluster> findRunningClusters();
    
    /**
     * 查找空闲超时的会话集群
     */
    @Query("SELECT sc FROM SessionCluster sc WHERE " +
           "sc.status = 'RUNNING' AND " +
           "sc.lastActivity < :timeoutThreshold")
    List<SessionCluster> findIdleTimeoutClusters(@Param("timeoutThreshold") Instant timeoutThreshold);
    
    /**
     * 统计工作空间的会话集群数量
     */
    @Query("SELECT COUNT(sc) FROM SessionCluster sc WHERE sc.workspaceId = :workspaceId")
    long countByWorkspaceId(@Param("workspaceId") String workspaceId);
    
    /**
     * 统计各状态的会话集群数量
     */
    @Query("SELECT sc.status, COUNT(sc) FROM SessionCluster sc WHERE sc.workspaceId = :workspaceId GROUP BY sc.status")
    List<Object[]> countByStatusInWorkspace(@Param("workspaceId") String workspaceId);
    
    /**
     * 查找最近活跃的会话集群
     */
    @Query("SELECT sc FROM SessionCluster sc WHERE sc.workspaceId = :workspaceId ORDER BY sc.lastActivity DESC")
    Page<SessionCluster> findRecentlyActiveInWorkspace(@Param("workspaceId") String workspaceId, 
                                                      Pageable pageable);
    
    /**
     * 检查工作空间中是否存在指定名称的会话集群
     */
    boolean existsByWorkspaceIdAndName(String workspaceId, String name);
}