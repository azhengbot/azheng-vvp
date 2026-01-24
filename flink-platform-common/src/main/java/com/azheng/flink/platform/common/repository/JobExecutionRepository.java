package com.azheng.flink.platform.common.repository;

import com.azheng.flink.platform.common.entity.JobExecution;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * 作业执行记录仓库接口
 * 需求：3.2, 3.3, 3.4, 3.5
 */
@Repository
public interface JobExecutionRepository extends JpaRepository<JobExecution, String> {
    
    /**
     * 根据部署ID查找作业执行记录
     */
    Page<JobExecution> findByDeploymentId(String deploymentId, Pageable pageable);
    
    /**
     * 根据Flink作业ID查找执行记录
     */
    Optional<JobExecution> findByFlinkJobId(String flinkJobId);
    
    /**
     * 根据状态查找作业执行记录
     */
    List<JobExecution> findByStatus(JobExecution.JobExecutionStatus status);
    
    /**
     * 根据部署ID和状态查找作业执行记录
     */
    List<JobExecution> findByDeploymentIdAndStatus(String deploymentId, 
                                                  JobExecution.JobExecutionStatus status);
    
    /**
     * 查找运行中的作业执行记录
     */
    @Query("SELECT je FROM JobExecution je WHERE je.status = 'RUNNING'")
    List<JobExecution> findRunningExecutions();
    
    /**
     * 查找指定时间范围内的作业执行记录
     */
    @Query("SELECT je FROM JobExecution je WHERE " +
           "je.startTime >= :startTime AND je.startTime <= :endTime")
    List<JobExecution> findByStartTimeBetween(@Param("startTime") Instant startTime, 
                                            @Param("endTime") Instant endTime);
    
    /**
     * 查找失败的作业执行记录
     */
    @Query("SELECT je FROM JobExecution je WHERE je.status = 'FAILED' AND je.errorMessage IS NOT NULL")
    Page<JobExecution> findFailedExecutions(Pageable pageable);
    
    /**
     * 统计部署的作业执行记录数量
     */
    @Query("SELECT COUNT(je) FROM JobExecution je WHERE je.deploymentId = :deploymentId")
    long countByDeploymentId(@Param("deploymentId") String deploymentId);
    
    /**
     * 统计各状态的作业执行记录数量
     */
    @Query("SELECT je.status, COUNT(je) FROM JobExecution je WHERE je.deploymentId = :deploymentId GROUP BY je.status")
    List<Object[]> countByStatusForDeployment(@Param("deploymentId") String deploymentId);
    
    /**
     * 查找部署的最新作业执行记录
     */
    @Query("SELECT je FROM JobExecution je WHERE je.deploymentId = :deploymentId ORDER BY je.createdAt DESC")
    Page<JobExecution> findLatestByDeploymentId(@Param("deploymentId") String deploymentId, 
                                              Pageable pageable);
    
    /**
     * 查找长时间运行的作业
     */
    @Query("SELECT je FROM JobExecution je WHERE " +
           "je.status = 'RUNNING' AND " +
           "je.startTime < :threshold")
    List<JobExecution> findLongRunningExecutions(@Param("threshold") Instant threshold);
    
    /**
     * 查找部署的当前活跃执行记录
     */
    @Query("SELECT je FROM JobExecution je WHERE " +
           "je.deploymentId = :deploymentId AND " +
           "je.status IN ('RUNNING', 'INITIALIZING', 'RESTARTING')")
    List<JobExecution> findActiveExecutionsByDeploymentId(@Param("deploymentId") String deploymentId);
}