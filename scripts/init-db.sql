-- 初始化数据库脚本

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS flink_platform;

-- 使用数据库
\c flink_platform;

-- 创建扩展
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- 创建工作空间表
CREATE TABLE IF NOT EXISTS workspaces (
    id VARCHAR(36) PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(255) NOT NULL,
    description TEXT,
    resource_quota JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 创建用户表
CREATE TABLE IF NOT EXISTS users (
    id VARCHAR(36) PRIMARY KEY DEFAULT uuid_generate_v4(),
    username VARCHAR(255) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    profile JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 创建用户工作空间关联表
CREATE TABLE IF NOT EXISTS user_workspaces (
    user_id VARCHAR(36) REFERENCES users(id) ON DELETE CASCADE,
    workspace_id VARCHAR(36) REFERENCES workspaces(id) ON DELETE CASCADE,
    role VARCHAR(50) NOT NULL,
    permissions JSONB,
    joined_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, workspace_id)
);

-- 创建部署表
CREATE TABLE IF NOT EXISTS deployments (
    id VARCHAR(36) PRIMARY KEY DEFAULT uuid_generate_v4(),
    workspace_id VARCHAR(36) REFERENCES workspaces(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    type VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL,
    job_definition JSONB NOT NULL,
    configuration JSONB,
    created_by VARCHAR(36) REFERENCES users(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 创建会话集群表
CREATE TABLE IF NOT EXISTS session_clusters (
    id VARCHAR(36) PRIMARY KEY DEFAULT uuid_generate_v4(),
    workspace_id VARCHAR(36) REFERENCES workspaces(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL,
    resource_config JSONB NOT NULL,
    last_activity TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 创建SQL草稿表
CREATE TABLE IF NOT EXISTS sql_drafts (
    id VARCHAR(36) PRIMARY KEY DEFAULT uuid_generate_v4(),
    workspace_id VARCHAR(36) REFERENCES workspaces(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    sql_content TEXT,
    session_cluster_id VARCHAR(36) REFERENCES session_clusters(id) ON DELETE SET NULL,
    created_by VARCHAR(36) REFERENCES users(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_workspaces_name ON workspaces(name);
CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_deployments_workspace ON deployments(workspace_id);
CREATE INDEX IF NOT EXISTS idx_deployments_status ON deployments(status);
CREATE INDEX IF NOT EXISTS idx_deployments_created_by ON deployments(created_by);
CREATE INDEX IF NOT EXISTS idx_session_clusters_workspace ON session_clusters(workspace_id);
CREATE INDEX IF NOT EXISTS idx_session_clusters_status ON session_clusters(status);
CREATE INDEX IF NOT EXISTS idx_sql_drafts_workspace ON sql_drafts(workspace_id);
CREATE INDEX IF NOT EXISTS idx_sql_drafts_created_by ON sql_drafts(created_by);

-- 插入初始数据
INSERT INTO workspaces (id, name, description, resource_quota) VALUES 
('default-workspace', '默认工作空间', '系统默认工作空间', '{"cpu": 10, "memory": "20Gi"}')
ON CONFLICT (id) DO NOTHING;

INSERT INTO users (id, username, email, password_hash, profile) VALUES 
('admin-user', 'admin', 'admin@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfFVMLkxNvuxL7cyGH0B7xRe', '{"role": "admin"}')
ON CONFLICT (id) DO NOTHING;

INSERT INTO user_workspaces (user_id, workspace_id, role, permissions) VALUES 
('admin-user', 'default-workspace', 'OWNER', '{"all": true}')
ON CONFLICT (user_id, workspace_id) DO NOTHING;