import React from 'react';
import { Typography, Card, Row, Col, Statistic, Space, Button } from 'antd';
import { 
  CodeOutlined,
  DeploymentUnitOutlined,
  MonitorOutlined,
  PlusOutlined
} from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../hooks/useAuth';

const { Title, Text } = Typography;

const Dashboard: React.FC = () => {
  const navigate = useNavigate();
  const { user } = useAuth();

  const quickActions = [
    {
      key: 'sql-editor',
      icon: <CodeOutlined />,
      title: '打开SQL编辑器',
      description: '创建和编辑Flink SQL查询',
      path: '/sql-editor'
    },
    {
      key: 'create-deployment',
      icon: <DeploymentUnitOutlined />,
      title: '创建新部署',
      description: '部署Flink作业到集群',
      path: '/deployments/create'
    },
    {
      key: 'monitoring',
      icon: <MonitorOutlined />,
      title: '查看监控',
      description: '监控作业运行状态和指标',
      path: '/monitoring'
    }
  ];

  const sqlTemplates = [
    {
      title: '数据查询',
      description: '基本的SELECT查询示例',
      sql: 'SELECT * FROM source_table LIMIT 10;'
    },
    {
      title: '窗口聚合',
      description: '滚动窗口聚合查询',
      sql: `SELECT 
  window_start,
  window_end,
  COUNT(*) as event_count
FROM TABLE(
  TUMBLE(TABLE source_table, DESCRIPTOR(event_time), INTERVAL '1' MINUTE)
)
GROUP BY window_start, window_end;`
    },
    {
      title: '流表连接',
      description: '两个流表的连接查询',
      sql: `SELECT 
  a.id,
  a.name,
  b.value
FROM stream_a a
JOIN stream_b b ON a.id = b.id
WHERE a.event_time BETWEEN b.event_time - INTERVAL '5' MINUTE 
                        AND b.event_time + INTERVAL '5' MINUTE;`
    }
  ];

  return (
    <div>
      <Title level={2}>仪表板</Title>
      
      {/* 统计卡片 */}
      <Row gutter={[16, 16]} style={{ marginBottom: 24 }}>
        <Col span={6}>
          <Card>
            <Statistic
              title="活跃部署"
              value={0}
              valueStyle={{ color: '#3f8600' }}
              suffix="个"
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic
              title="运行中作业"
              value={0}
              valueStyle={{ color: '#1890ff' }}
              suffix="个"
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic
              title="会话集群"
              value={0}
              valueStyle={{ color: '#722ed1' }}
              suffix="个"
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic
              title="SQL草稿"
              value={0}
              valueStyle={{ color: '#fa8c16' }}
              suffix="个"
            />
          </Card>
        </Col>
      </Row>

      <Row gutter={[16, 16]}>
        {/* 用户信息 */}
        <Col span={12}>
          <Card title="用户信息" style={{ height: '100%' }}>
            <Row gutter={16}>
              <Col span={12}>
                <Text strong>用户ID: </Text>
                <Text code>{user?.id}</Text>
              </Col>
              <Col span={12}>
                <Text strong>用户名: </Text>
                <Text>{user?.username}</Text>
              </Col>
            </Row>
            <Row gutter={16} style={{ marginTop: 8 }}>
              <Col span={12}>
                <Text strong>邮箱: </Text>
                <Text>{user?.email}</Text>
              </Col>
              <Col span={12}>
                <Text strong>角色: </Text>
                <Text>{user?.roles?.join(', ')}</Text>
              </Col>
            </Row>
          </Card>
        </Col>

        {/* 快速操作 */}
        <Col span={12}>
          <Card title="快速操作" style={{ height: '100%' }}>
            <Space direction="vertical" style={{ width: '100%' }}>
              {quickActions.map(action => (
                <Button
                  key={action.key}
                  type="default"
                  icon={action.icon}
                  block
                  onClick={() => navigate(action.path)}
                  style={{ textAlign: 'left', height: 'auto', padding: '12px 16px' }}
                >
                  <div>
                    <div style={{ fontWeight: 'bold' }}>{action.title}</div>
                    <div style={{ fontSize: '12px', color: '#666', marginTop: '4px' }}>
                      {action.description}
                    </div>
                  </div>
                </Button>
              ))}
            </Space>
          </Card>
        </Col>
      </Row>

      {/* SQL模板 */}
      <Card title="SQL模板" style={{ marginTop: 16 }}>
        <Row gutter={[16, 16]}>
          {sqlTemplates.map((template, index) => (
            <Col span={8} key={index}>
              <Card 
                size="small" 
                title={template.title}
                extra={
                  <Button 
                    type="link" 
                    size="small"
                    onClick={() => navigate('/sql-editor', { 
                      state: { initialSql: template.sql } 
                    })}
                  >
                    使用模板
                  </Button>
                }
              >
                <Text type="secondary" style={{ fontSize: '12px' }}>
                  {template.description}
                </Text>
                <pre style={{ 
                  fontSize: '11px', 
                  background: '#f5f5f5', 
                  padding: '8px', 
                  borderRadius: '4px',
                  marginTop: '8px',
                  overflow: 'hidden',
                  textOverflow: 'ellipsis',
                  whiteSpace: 'pre-wrap',
                  maxHeight: '100px'
                }}>
                  {template.sql}
                </pre>
              </Card>
            </Col>
          ))}
        </Row>
      </Card>
    </div>
  );
};

export default Dashboard;