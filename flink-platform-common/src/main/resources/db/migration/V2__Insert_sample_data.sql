-- 插入示例数据用于测试
-- 需求：测试数据

-- 插入示例用户
INSERT INTO users (id, username, email, password_hash, created_at, updated_at) VALUES
('user-1', 'admin', 'admin@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9P8jW9TukLv.Saa', 
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('user-2', 'developer', 'developer@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9P8jW9TukLv.Saa', 
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('user-3', 'viewer', 'viewer@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9P8jW9TukLv.Saa', 
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 插入示例工作空间
INSERT INTO workspaces (id, name, description, resource_quota, created_at, updated_at) VALUES
('workspace-1', 'Default Workspace', '默认工作空间，用于开发和测试', 
 '{"cpu": 10, "memory": "20Gi", "storage": "100Gi"}', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('workspace-2', 'Production Workspace', '生产环境工作空间', 
 '{"cpu": 50, "memory": "100Gi", "storage": "500Gi"}', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 插入用户工作空间关联
INSERT INTO user_workspaces (user_id, workspace_id, role, permissions, joined_at) VALUES
('user-1', 'workspace-1', 'OWNER', '{"admin": true}', CURRENT_TIMESTAMP),
('user-1', 'workspace-2', 'OWNER', '{"admin": true}', CURRENT_TIMESTAMP),
('user-2', 'workspace-1', 'DEVELOPER', '{"develop": true}', CURRENT_TIMESTAMP),
('user-3', 'workspace-1', 'VIEWER', '{"view": true}', CURRENT_TIMESTAMP);

-- 插入示例会话集群
INSERT INTO session_clusters (id, workspace_id, name, status, resource_config, last_activity, created_at) VALUES
('cluster-1', 'workspace-1', 'Development Cluster', 'RUNNING', 
 '{"taskmanager.numberOfTaskSlots": 2, "parallelism.default": 2, "jobmanager.memory.process.size": "1600m", "taskmanager.memory.process.size": "1728m"}', 
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('cluster-2', 'workspace-1', 'Test Cluster', 'STOPPED', 
 '{"taskmanager.numberOfTaskSlots": 1, "parallelism.default": 1, "jobmanager.memory.process.size": "1024m", "taskmanager.memory.process.size": "1024m"}', 
 CURRENT_TIMESTAMP - INTERVAL '1 hour', CURRENT_TIMESTAMP - INTERVAL '2 hours');

-- 插入示例SQL草稿
INSERT INTO sql_drafts (id, workspace_id, name, sql_content, session_cluster_id, created_by, created_at, updated_at) VALUES
('draft-1', 'workspace-1', 'Sample Query', 'SELECT COUNT(*) FROM test_table', 'cluster-1', 'user-2', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('draft-2', 'workspace-1', 'Window Aggregation', 
 'SELECT window_start, window_end, COUNT(*) as cnt FROM TABLE(TUMBLE(TABLE test_table, DESCRIPTOR(ts), INTERVAL ''1'' MINUTE)) GROUP BY window_start, window_end', 
 'cluster-1', 'user-2', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 插入示例部署
INSERT INTO deployments (id, workspace_id, name, type, status, job_definition, configuration, created_by, created_at, updated_at) VALUES
('deployment-1', 'workspace-1', 'Sample SQL Job', 'SQL', 'CREATED', 
 '{"sql": "SELECT * FROM source_table", "mode": "STREAMING"}', 
 '{"parallelism": 2, "checkpointing": {"interval": 60000}}', 
 'user-2', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('deployment-2', 'workspace-1', 'Batch Processing Job', 'SQL', 'RUNNING', 
 '{"sql": "SELECT COUNT(*) FROM batch_table", "mode": "BATCH"}', 
 '{"parallelism": 1}', 
 'user-2', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 插入示例目录
INSERT INTO catalogs (id, workspace_id, name, type, configuration, created_at) VALUES
('catalog-1', 'workspace-1', 'Default Catalog', 'MEMORY', '{}', CURRENT_TIMESTAMP),
('catalog-2', 'workspace-1', 'Hive Catalog', 'HIVE', 
 '{"hive-conf-dir": "/opt/hive/conf", "default-database": "default"}', CURRENT_TIMESTAMP);

-- 插入示例数据库
INSERT INTO databases (id, catalog_id, name, properties, created_at) VALUES
('database-1', 'catalog-1', 'default', '{}', CURRENT_TIMESTAMP),
('database-2', 'catalog-2', 'test_db', '{"location": "/warehouse/test_db"}', CURRENT_TIMESTAMP);

-- 插入示例表
INSERT INTO tables (id, database_id, name, schema, properties, created_at) VALUES
('table-1', 'database-1', 'test_table', 
 '{"columns": [{"name": "id", "type": "BIGINT"}, {"name": "name", "type": "STRING"}, {"name": "ts", "type": "TIMESTAMP"}]}', 
 '{"connector": "datagen"}', CURRENT_TIMESTAMP),
('table-2', 'database-2', 'user_events', 
 '{"columns": [{"name": "user_id", "type": "BIGINT"}, {"name": "event_type", "type": "STRING"}, {"name": "event_time", "type": "TIMESTAMP"}]}', 
 '{"connector": "kafka", "topic": "user_events"}', CURRENT_TIMESTAMP);

-- 插入示例连接器
INSERT INTO connectors (id, catalog_id, name, type, configuration, created_at) VALUES
('connector-1', 'catalog-1', 'Kafka Source', 'kafka', 
 '{"bootstrap.servers": "localhost:9092", "group.id": "flink-consumer"}', CURRENT_TIMESTAMP),
('connector-2', 'catalog-1', 'MySQL Sink', 'jdbc', 
 '{"url": "jdbc:mysql://localhost:3306/test", "table-name": "results"}', CURRENT_TIMESTAMP);

-- 插入示例用户定义函数
INSERT INTO user_functions (id, catalog_id, name, class_name, jar_path, properties, created_at) VALUES
('function-1', 'catalog-1', 'my_upper', 'com.example.MyUpperFunction', '/path/to/my-functions.jar', 
 '{"description": "Convert string to uppercase"}', CURRENT_TIMESTAMP),
('function-2', 'catalog-1', 'calculate_score', 'com.example.ScoreCalculator', '/path/to/score-functions.jar', 
 '{"description": "Calculate user score based on events"}', CURRENT_TIMESTAMP);

-- 插入示例作业执行记录
INSERT INTO job_executions (id, deployment_id, flink_job_id, status, start_time, execution_config, created_at, updated_at) VALUES
('execution-1', 'deployment-2', 'flink-job-123456', 'RUNNING', CURRENT_TIMESTAMP - INTERVAL '30 minutes', 
 '{"parallelism": 1, "checkpointing": {"interval": 60000}}', CURRENT_TIMESTAMP - INTERVAL '30 minutes', CURRENT_TIMESTAMP),
('execution-2', 'deployment-1', 'flink-job-789012', 'FAILED', CURRENT_TIMESTAMP - INTERVAL '1 hour', 
 '{"parallelism": 2}', CURRENT_TIMESTAMP - INTERVAL '1 hour', CURRENT_TIMESTAMP - INTERVAL '50 minutes');

-- 更新失败执行记录的错误信息
UPDATE job_executions SET 
    error_message = 'Table ''source_table'' was not found in any of the catalogs',
    end_time = CURRENT_TIMESTAMP - INTERVAL '50 minutes'
WHERE id = 'execution-2';

-- 插入示例部署配置
INSERT INTO deployment_configs (id, deployment_id, config_key, config_value, description, created_at, updated_at) VALUES
('config-1', 'deployment-1', 'parallelism.default', '2', '默认并行度', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('config-2', 'deployment-1', 'state.checkpoints.dir', 'file:///tmp/checkpoints', '检查点存储目录', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('config-3', 'deployment-1', 'state.checkpoints.num-retained', '3', '保留的检查点数量', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('config-4', 'deployment-2', 'execution.runtime-mode', 'BATCH', '执行模式', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);