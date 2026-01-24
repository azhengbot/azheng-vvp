import React from 'react';
import { Layout, Menu, Button, Avatar, Dropdown, Space, Typography, Card, Row, Col, Statistic } from 'antd';
import { 
  UserOutlined, 
  LogoutOutlined, 
  DashboardOutlined,
  CodeOutlined,
  DeploymentUnitOutlined,
  MonitorOutlined,
  SettingOutlined
} from '@ant-design/icons';

const { Header, Sider, Content } = Layout;
const { Title, Text } = Typography;

interface DashboardProps {
  user: {
    id: string;
    username: string;
    email: string;
    roles: string[];
  };
  onLogout: () => void;
}

const Dashboard: React.FC<DashboardProps> = ({ user, onLogout }) => {
  const handleLogout = () => {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
    onLogout();
  };

  const userMenu = (
    <Menu>
      <Menu.Item key="profile" icon={<UserOutlined />}>
        个人资料
      </Menu.Item>
      <Menu.Item key="settings" icon={<SettingOutlined />}>
        设置
      </Menu.Item>
      <Menu.Divider />
      <Menu.Item key="logout" icon={<LogoutOutlined />} onClick={handleLogout}>
        退出登录
      </Menu.Item>
    </Menu>
  );

  const sidebarMenu = [
    {
      key: 'dashboard',
      icon: <DashboardOutlined />,
      label: '仪表板',
    },
    {
      key: 'sql-editor',
      icon: <CodeOutlined />,
      label: 'SQL编辑器',
    },
    {
      key: 'deployments',
      icon: <DeploymentUnitOutlined />,
      label: '部署管理',
    },
    {
      key: 'monitoring',
      icon: <MonitorOutlined />,
      label: '监控中心',
    },
  ];

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Header style={{ 
        background: '#fff', 
        padding: '0 24px', 
        boxShadow: '0 2px 8px rgba(0,0,0,0.1)',
        display: 'flex',
        justifyContent: 'space-between',
        alignItems: 'center'
      }}>
        <Title level={3} style={{ margin: 0, color: '#1890ff' }}>
          阿正Flink开发平台
        </Title>
        
        <Space>
          <Text>欢迎，{user.username}</Text>
          <Dropdown overlay={userMenu} placement="bottomRight">
            <Button type="text" style={{ border: 'none' }}>
              <Avatar icon={<UserOutlined />} />
            </Button>
          </Dropdown>
        </Space>
      </Header>

      <Layout>
        <Sider width={200} style={{ background: '#fff' }}>
          <Menu
            mode="inline"
            defaultSelectedKeys={['dashboard']}
            style={{ height: '100%', borderRight: 0 }}
            items={sidebarMenu}
          />
        </Sider>

        <Layout style={{ padding: '24px' }}>
          <Content style={{ 
            background: '#fff', 
            padding: 24, 
            margin: 0, 
            minHeight: 280,
            borderRadius: '8px'
          }}>
            <Title level={2}>仪表板</Title>
            
            <Row gutter={[16, 16]} style={{ marginBottom: 24 }}>
              <Col span={6}>
                <Card>
                  <Statistic
                    title="活跃部署"
                    value={0}
                    valueStyle={{ color: '#3f8600' }}
                  />
                </Card>
              </Col>
              <Col span={6}>
                <Card>
                  <Statistic
                    title="运行中作业"
                    value={0}
                    valueStyle={{ color: '#1890ff' }}
                  />
                </Card>
              </Col>
              <Col span={6}>
                <Card>
                  <Statistic
                    title="会话集群"
                    value={0}
                    valueStyle={{ color: '#722ed1' }}
                  />
                </Card>
              </Col>
              <Col span={6}>
                <Card>
                  <Statistic
                    title="SQL草稿"
                    value={0}
                    valueStyle={{ color: '#fa8c16' }}
                  />
                </Card>
              </Col>
            </Row>

            <Card title="用户信息" style={{ marginBottom: 16 }}>
              <Row gutter={16}>
                <Col span={12}>
                  <Text strong>用户ID: </Text>
                  <Text code>{user.id}</Text>
                </Col>
                <Col span={12}>
                  <Text strong>用户名: </Text>
                  <Text>{user.username}</Text>
                </Col>
              </Row>
              <Row gutter={16} style={{ marginTop: 8 }}>
                <Col span={12}>
                  <Text strong>邮箱: </Text>
                  <Text>{user.email}</Text>
                </Col>
                <Col span={12}>
                  <Text strong>角色: </Text>
                  <Text>{user.roles.join(', ')}</Text>
                </Col>
              </Row>
            </Card>

            <Card title="快速操作">
              <Space wrap>
                <Button type="primary" icon={<CodeOutlined />}>
                  打开SQL编辑器
                </Button>
                <Button icon={<DeploymentUnitOutlined />}>
                  创建新部署
                </Button>
                <Button icon={<MonitorOutlined />}>
                  查看监控
                </Button>
              </Space>
            </Card>
          </Content>
        </Layout>
      </Layout>
    </Layout>
  );
};

export default Dashboard;