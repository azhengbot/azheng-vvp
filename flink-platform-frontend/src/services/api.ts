import axios from 'axios';

// API 基础配置
const API_BASE_URL = 'http://localhost:8081/api/v1';

// 创建 axios 实例
export const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
});

// 请求拦截器 - 添加认证 token
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('accessToken');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// 响应拦截器 - 处理认证错误
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      // 清除过期的 token
      localStorage.removeItem('accessToken');
      localStorage.removeItem('refreshToken');
      // 重定向到登录页面
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

// 认证相关 API
export interface LoginRequest {
  username: string;
  password: string;
}

export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
  confirmPassword: string;
}

export interface LoginResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  user: {
    id: string;
    username: string;
    email: string;
    roles: string[];
  };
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

// 认证 API
export const authApi = {
  login: (data: LoginRequest) => 
    api.post<ApiResponse<LoginResponse>>('/auth/login', data),
  
  register: (data: RegisterRequest) => 
    api.post<ApiResponse<LoginResponse>>('/auth/register', data),
  
  refreshToken: (refreshToken: string) => 
    api.post<ApiResponse<LoginResponse>>('/auth/refresh', { refreshToken }),
  
  logout: () => 
    api.post<ApiResponse<void>>('/auth/logout'),
  
  getCurrentUser: () => 
    api.get<ApiResponse<LoginResponse['user']>>('/auth/me'),
  
  validateToken: () => 
    api.post<ApiResponse<boolean>>('/auth/validate'),
};

export default api;