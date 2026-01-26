import React from 'react';
import { Layout, Menu, Button, Avatar, Dropdown, Space, Typography, theme } from 'antd';
import { Outlet, useNavigate, useLocation } from 'react-router-dom';
import { 
  UserOutlined, 
  LogoutOutlined, 
  DashboardOutlined,
  CodeOutlined,
  DeploymentUnitOutlined,
  MonitorOutlined,
  SettingOutlined,
  DatabaseOutlined,
  ApiOutlined,
  MenuFoldOutlined,
  MenuUnfoldOutlined
} from '@ant-design/icons';
import { useAuth } from '../../hooks/useAuth';
import { useAppStore } from '../../store';

const { Header, Sider, Content } = Layout;
const { Title, Text } = Typography;

const AppLayout: React.FC = () => {
  const navigate = useNavigate();
  const location = useLocation();
  const { user, logout } = useAuth();
  const { sidebarCollapsed, toggleSidebar } = useAppStore();
  const {
    token: { colorBgContainer },
  } = theme.useToken();

  const handleLogout = () => {
    logout();
  };

  const userMenuItems = [
    {
      key: 'profile',
      icon: <UserOutlined />,
      label: '个人资料',
    },
    {
      key: 'settings',
      icon: <SettingOutlined />,
      label: '设置',
    },
    {
      type: 'divider' as const,
    },
    {
      key: 'logout',
      icon: <LogoutOutlined />,
      label: '退出登录',
      onClick: handleLogout,
    },
  ];

  const sidebarMenu = [
    {
      key: '/',
      icon: <DashboardOutlined />,
      label: '仪表板',
    },
    {
      key: '/sql-editor',
      icon: <CodeOutlined />,
      label: 'SQL编辑器',
    },
    {
      key: '/deployments',
      icon: <DeploymentUnitOutlined />,
      label: '部署管理',
    },
    {
      key: '/monitoring',
      icon: <MonitorOutlined />,
      label: '监控中心',
    },
    {
      key: '/catalog',
      icon: <DatabaseOutlined />,
      label: '数据目录',
    },
    {
      key: '/connectors',
      icon: <ApiOutlined />,
      label: '连接器',
    },
  ];

  const handleMenuClick = ({ key }: { key: string }) => {
    navigate(key);
  };

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Header style={{ 
        background: colorBgContainer, 
        padding: '0 24px', 
        boxShadow: '0 2px 8px rgba(0,0,0,0.1)',
        display: 'flex',
        justifyContent: 'space-between',
        alignItems: 'center',
        position: 'sticky',
        top: 0,
        zIndex: 1000
      }}>
        <div style={{ display: 'flex', alignItems: 'center' }}>
          <Button
            type="text"
            icon={sidebarCollapsed ? <MenuUnfoldOutlined /> : <MenuFoldOutlined />}
            onClick={toggleSidebar}
            style={{ marginRight: 16 }}
          />
          <Title level={3} style={{ margin: 0, color: '#1890ff' }}>
            阿正Flink开发平台
          </Title>
        </div>
        
        <Space>
          <Text>欢迎，{user?.username}</Text>
          <Dropdown menu={{ items: userMenuItems }} placement="bottomRight">
            <Button type="text" style={{ border: 'none' }}>
              <Avatar icon={<UserOutlined />} />
            </Button>
          </Dropdown>
        </Space>
      </Header>

      <Layout>
        <Sider 
          width={200} 
          style={{ background: colorBgContainer }}
          collapsed={sidebarCollapsed}
          collapsible
          trigger={null}
        >
          <Menu
            mode="inline"
            selectedKeys={[location.pathname]}
            style={{ height: '100%', borderRight: 0 }}
            items={sidebarMenu}
            onClick={handleMenuClick}
          />
        </Sider>

        <Layout style={{ padding: '24px' }}>
          <Content style={{ 
            background: colorBgContainer, 
            padding: 24, 
            margin: 0, 
            minHeight: 280,
            borderRadius: '8px'
          }}>
            <Outlet />
          </Content>
        </Layout>
      </Layout>
    </Layout>
  );
};

export default AppLayout;