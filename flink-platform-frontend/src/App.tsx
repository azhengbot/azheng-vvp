import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { ConfigProvider, Spin } from 'antd';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import zhCN from 'antd/locale/zh_CN';
import LoginForm from './components/LoginForm';
import AppLayout from './components/Layout/AppLayout';
import Dashboard from './pages/Dashboard';
import SqlEditor from './pages/SqlEditor';
import Deployments from './pages/Deployments';
import Monitoring from './pages/Monitoring';
import Catalog from './pages/Catalog';
import Connectors from './pages/Connectors';
import { useAuth } from './hooks/useAuth';

// 创建 React Query 客户端
const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      retry: false,
      staleTime: 5 * 60 * 1000, // 5分钟
      refetchOnWindowFocus: false,
      refetchOnMount: false,
    },
  },
});

// 应用内容组件
const AppContent: React.FC = () => {
  const { isAuthenticated, isCheckingAuth } = useAuth();

  if (isCheckingAuth) {
    return (
      <div style={{ 
        display: 'flex', 
        justifyContent: 'center', 
        alignItems: 'center', 
        height: '100vh' 
      }}>
        <Spin size="large" />
      </div>
    );
  }

  return (
    <Router>
      <Routes>
        {/* 公共路由 */}
        <Route 
          path="/login" 
          element={
            isAuthenticated ? <Navigate to="/" replace /> : <LoginForm />
          } 
        />
        
        {/* 受保护的路由 */}
        <Route 
          path="/*" 
          element={
            isAuthenticated ? (
              <AppLayout />
            ) : (
              <Navigate to="/login" replace />
            )
          }
        >
          <Route index element={<Dashboard />} />
          <Route path="sql-editor" element={<SqlEditor />} />
          <Route path="deployments" element={<Deployments />} />
          <Route path="monitoring" element={<Monitoring />} />
          <Route path="catalog" element={<Catalog />} />
          <Route path="connectors" element={<Connectors />} />
        </Route>
      </Routes>
    </Router>
  );
};

function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <ConfigProvider locale={zhCN}>
        <AppContent />
      </ConfigProvider>
    </QueryClientProvider>
  );
}

export default App;
