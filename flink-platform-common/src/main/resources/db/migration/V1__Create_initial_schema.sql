-- 阿正Flink开发平台初始数据库架构
-- 需求：14.1, 14.4

-- 创建用户表
CREATE TABLE users (
    id VARCHAR(36) PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);

-- 创建工作空间表
CREATE TABLE workspaces (
    id VARCHAR(36) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    resource_quota JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_workspaces_name ON workspaces(name);

-- 创建用户工作空间关联表
CREATE TABLE user_workspaces (
    user_id VARCHAR(36) REFERENCES users(id) ON DELETE CASCADE,
    workspace_id VARCHAR(36) REFERENCES workspaces(id) ON DELETE CASCADE,
    role VARCHAR(50) NOT NULL,
    permissions JSONB,
    joined_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, workspace_id)
);

-- 创建部署表
CREATE TABLE deployments (
    id VARCHAR(36) PRIMARY KEY,
    workspace_id VARCHAR(36) REFERENCES workspaces(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    type VARCHAR(50) NOT NULL, -- 'SQL', 'JAR', 'PYTHON'
    status VARCHAR(50) NOT NULL, -- 'CREATED', 'RUNNING', 'STOPPED', 'FAILED'
    job_definition JSONB NOT NULL,
    configuration JSONB,
    created_by VARCHAR(36) REFERENCES users(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_deployments_workspace ON deployments(workspace_id);
CREATE INDEX idx_deployments_status ON deployments(status);
CREATE INDEX idx_deployments_created_by ON deployments(created_by);

-- 创建会话集群表
CREATE TABLE session_clusters (
    id VARCHAR(36) PRIMARY KEY,
    workspace_id VARCHAR(36) REFERENCES workspaces(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL, -- 'STARTING', 'RUNNING', 'STOPPING', 'STOPPED'
    resource_config JSONB NOT NULL,
    last_activity TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_session_clusters_workspace ON session_clusters(workspace_id);
CREATE INDEX idx_session_clusters_status ON session_clusters(status);

-- 创建SQL草稿表
CREATE TABLE sql_drafts (
    id VARCHAR(36) PRIMARY KEY,
    workspace_id VARCHAR(36) REFERENCES workspaces(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    sql_content TEXT,
    session_cluster_id VARCHAR(36) REFERENCES session_clusters(id) ON DELETE SET NULL,
    created_by VARCHAR(36) REFERENCES users(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_sql_drafts_workspace ON sql_drafts(workspace_id);
CREATE INDEX idx_sql_drafts_created_by ON sql_drafts(created_by);

-- 创建目录表
CREATE TABLE catalogs (
    id VARCHAR(36) PRIMARY KEY,
    workspace_id VARCHAR(36) REFERENCES workspaces(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    type VARCHAR(50) NOT NULL,
    configuration JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 创建数据库表
CREATE TABLE databases (
    id VARCHAR(36) PRIMARY KEY,
    catalog_id VARCHAR(36) REFERENCES catalogs(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    properties JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 创建表表
CREATE TABLE tables (
    id VARCHAR(36) PRIMARY KEY,
    database_id VARCHAR(36) REFERENCES databases(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    schema JSONB,
    properties JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 创建连接器表
CREATE TABLE connectors (
    id VARCHAR(36) PRIMARY KEY,
    catalog_id VARCHAR(36) REFERENCES catalogs(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    type VARCHAR(100) NOT NULL,
    configuration JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 创建用户定义函数表
CREATE TABLE user_functions (
    id VARCHAR(36) PRIMARY KEY,
    catalog_id VARCHAR(36) REFERENCES catalogs(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    class_name VARCHAR(500) NOT NULL,
    jar_path VARCHAR(1000),
    properties JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 创建作业执行记录表
CREATE TABLE job_executions (
    id VARCHAR(36) PRIMARY KEY,
    deployment_id VARCHAR(36) REFERENCES deployments(id) ON DELETE CASCADE,
    flink_job_id VARCHAR(100),
    status VARCHAR(50) NOT NULL,
    start_time TIMESTAMP WITH TIME ZONE,
    end_time TIMESTAMP WITH TIME ZONE,
    execution_config JSONB,
    error_message TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_job_executions_deployment ON job_executions(deployment_id);
CREATE INDEX idx_job_executions_status ON job_executions(status);

-- 创建部署配置表
CREATE TABLE deployment_configs (
    id VARCHAR(36) PRIMARY KEY,
    deployment_id VARCHAR(36) REFERENCES deployments(id) ON DELETE CASCADE,
    config_key VARCHAR(255) NOT NULL,
    config_value TEXT,
    description VARCHAR(1000),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_deployment_configs_deployment ON deployment_configs(deployment_id);
CREATE INDEX idx_deployment_configs_key ON deployment_configs(config_key);

-- 创建更新时间触发器函数
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- 为需要自动更新updated_at的表创建触发器
CREATE TRIGGER update_users_updated_at BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_workspaces_updated_at BEFORE UPDATE ON workspaces
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_deployments_updated_at BEFORE UPDATE ON deployments
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_sql_drafts_updated_at BEFORE UPDATE ON sql_drafts
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_job_executions_updated_at BEFORE UPDATE ON job_executions
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_deployment_configs_updated_at BEFORE UPDATE ON deployment_configs
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- 为会话集群的last_activity字段创建触发器
CREATE TRIGGER update_session_clusters_last_activity BEFORE UPDATE ON session_clusters
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();