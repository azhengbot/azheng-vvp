package com.azheng.flink.platform.common.repository;

import com.azheng.flink.platform.common.entity.DeploymentConfig;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 部署配置仓库接口
 * 需求：4.1, 4.2, 4.3, 4.4, 4.5
 */
@Repository
public interface DeploymentConfigRepository extends JpaRepository<DeploymentConfig, String> {
    
    /**
     * 根据部署ID查找配置
     */
    List<DeploymentConfig> findByDeploymentId(String deploymentId);
    
    /**
     * 根据部署ID查找配置（分页）
     */
    Page<DeploymentConfig> findByDeploymentId(String deploymentId, Pageable pageable);
    
    /**
     * 根据部署ID和配置键查找配置
     */
    Optional<DeploymentConfig> findByDeploymentIdAndConfigKey(String deploymentId, String configKey);
    
    /**
     * 根据配置键查找配置
     */
    List<DeploymentConfig> findByConfigKey(String configKey);
    
    /**
     * 根据配置键搜索配置
     */
    @Query("SELECT dc FROM DeploymentConfig dc WHERE " +
           "dc.deploymentId = :deploymentId AND " +
           "LOWER(dc.configKey) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<DeploymentConfig> searchByConfigKeyInDeployment(@Param("deploymentId") String deploymentId,
                                                        @Param("keyword") String keyword, 
                                                        Pageable pageable);
    
    /**
     * 根据配置值搜索配置
     */
    @Query("SELECT dc FROM DeploymentConfig dc WHERE " +
           "dc.deploymentId = :deploymentId AND " +
           "LOWER(dc.configValue) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<DeploymentConfig> searchByConfigValueInDeployment(@Param("deploymentId") String deploymentId,
                                                          @Param("keyword") String keyword, 
                                                          Pageable pageable);
    
    /**
     * 统计部署的配置数量
     */
    @Query("SELECT COUNT(dc) FROM DeploymentConfig dc WHERE dc.deploymentId = :deploymentId")
    long countByDeploymentId(@Param("deploymentId") String deploymentId);
    
    /**
     * 查找最近更新的配置
     */
    @Query("SELECT dc FROM DeploymentConfig dc WHERE dc.deploymentId = :deploymentId ORDER BY dc.updatedAt DESC")
    Page<DeploymentConfig> findRecentlyUpdatedInDeployment(@Param("deploymentId") String deploymentId, 
                                                          Pageable pageable);
    
    /**
     * 检查部署中是否存在指定配置键
     */
    boolean existsByDeploymentIdAndConfigKey(String deploymentId, String configKey);
    
    /**
     * 删除部署的所有配置
     */
    void deleteByDeploymentId(String deploymentId);
    
    /**
     * 根据配置键前缀查找配置
     */
    @Query("SELECT dc FROM DeploymentConfig dc WHERE " +
           "dc.deploymentId = :deploymentId AND " +
           "dc.configKey LIKE CONCAT(:prefix, '%')")
    List<DeploymentConfig> findByDeploymentIdAndConfigKeyStartingWith(@Param("deploymentId") String deploymentId,
                                                                     @Param("prefix") String prefix);
}