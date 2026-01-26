import { useEffect } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { message } from 'antd';
import { authApi, LoginRequest, RegisterRequest } from '../services/api';
import { useAppStore } from '../store';
import { User } from '../types';

export const useAuth = () => {
  const { user, setUser, logout } = useAppStore();
  const queryClient = useQueryClient();

  // 检查当前用户认证状态
  const { data: currentUser, isLoading: isCheckingAuth, error } = useQuery({
    queryKey: ['auth', 'currentUser'],
    queryFn: async () => {
      const token = localStorage.getItem('accessToken');
      if (!token) {
        throw new Error('No token found');
      }
      const response = await authApi.getCurrentUser();
      return response.data.data;
    },
    enabled: !!localStorage.getItem('accessToken') && !user,
    retry: false,
    staleTime: 5 * 60 * 1000, // 5分钟
    refetchOnWindowFocus: false,
    refetchOnMount: false,
  });

  // 处理认证错误
  useEffect(() => {
    if (error && localStorage.getItem('accessToken')) {
      // 如果有token但是查询失败，说明token可能过期了
      console.log('Authentication error, clearing tokens');
      logout();
    }
  }, [error, logout]);

  // 登录mutation
  const loginMutation = useMutation({
    mutationFn: (data: LoginRequest) => authApi.login(data),
    onSuccess: (response) => {
      if (response.data.success) {
        const { accessToken, refreshToken, user } = response.data.data;
        localStorage.setItem('accessToken', accessToken);
        localStorage.setItem('refreshToken', refreshToken);
        setUser(user);
        message.success('登录成功！');
      } else {
        message.error(response.data.error?.message || '登录失败');
      }
    },
    onError: (error: any) => {
      console.error('Login error:', error);
      message.error(error.response?.data?.error?.message || '登录失败，请检查网络连接');
    },
  });

  // 注册mutation
  const registerMutation = useMutation({
    mutationFn: (data: RegisterRequest) => authApi.register(data),
    onSuccess: (response) => {
      if (response.data.success) {
        const { accessToken, refreshToken, user } = response.data.data;
        localStorage.setItem('accessToken', accessToken);
        localStorage.setItem('refreshToken', refreshToken);
        setUser(user);
        message.success('注册成功！');
      } else {
        message.error(response.data.error?.message || '注册失败');
      }
    },
    onError: (error: any) => {
      console.error('Register error:', error);
      message.error(error.response?.data?.error?.message || '注册失败，请检查网络连接');
    },
  });

  // 登出mutation
  const logoutMutation = useMutation({
    mutationFn: () => authApi.logout(),
    onSuccess: () => {
      logout();
      queryClient.clear();
      message.success('已退出登录');
    },
    onError: () => {
      // 即使API调用失败，也要清除本地状态
      logout();
      queryClient.clear();
      message.success('已退出登录');
    },
  });

  // 当获取到用户信息时，更新store
  useEffect(() => {
    if (currentUser && !user) {
      setUser(currentUser);
    }
  }, [currentUser, user, setUser]);

  return {
    user,
    isAuthenticated: !!user,
    isCheckingAuth,
    login: loginMutation.mutate,
    register: registerMutation.mutate,
    logout: logoutMutation.mutate,
    isLoggingIn: loginMutation.isPending,
    isRegistering: registerMutation.isPending,
    isLoggingOut: logoutMutation.isPending,
  };
};