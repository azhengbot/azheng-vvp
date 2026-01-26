// 通用类型定义
export interface User {
  id: string;
  username: string;
  email: string;
  roles: string[];
}

export interface Workspace {
  id: string;
  name: string;
  description?: string;
  resourceQuota?: Record<string, any>;
  createdAt: string;
  updatedAt: string;
}

export interface Deployment {
  id: string;
  workspaceId: string;
  name: string;
  type: 'SQL' | 'JAR' | 'PYTHON';
  status: 'CREATED' | 'RUNNING' | 'STOPPED' | 'FAILED';
  jobDefinition: Record<string, any>;
  configuration?: Record<string, any>;
  createdBy: string;
  createdAt: string;
  updatedAt: string;
}

export interface SessionCluster {
  id: string;
  workspaceId: string;
  name: string;
  status: 'STARTING' | 'RUNNING' | 'STOPPING' | 'STOPPED';
  resourceConfig: Record<string, any>;
  lastActivity: string;
  createdAt: string;
}

export interface SqlDraft {
  id: string;
  workspaceId: string;
  name: string;
  sqlContent?: string;
  sessionClusterId?: string;
  createdBy: string;
  createdAt: string;
  updatedAt: string;
}

export interface ApiResponse<T> {
  success: boolean;
  data: T;
  message?: string;
  error?: {
    code: string;
    message: string;
    details?: any;
  };
  timestamp: string;
}

export interface PagedResult<T> {
  items: T[];
  pagination: {
    page: number;
    size: number;
    total: number;
    totalPages: number;
  };
}