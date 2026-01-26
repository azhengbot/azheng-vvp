import React, { useState, useRef, useEffect } from 'react';
import { 
  Layout, 
  Typography, 
  Button, 
  Space, 
  Card, 
  Select, 
  Tabs, 
  Table, 
  message,
  Spin,
  Tooltip,
  Modal,
  Input,
  Form,
  Tree,
  Collapse
} from 'antd';
import { 
  PlayCircleOutlined, 
  SaveOutlined, 
  FileOutlined,
  DatabaseOutlined,
  FunctionOutlined,
  SettingOutlined,
  FullscreenOutlined,
  FullscreenExitOutlined,
  PlusOutlined,
  FolderOutlined,
  TableOutlined
} from '@ant-design/icons';
import Editor from '@monaco-editor/react';
import { useLocation } from 'react-router-dom';
import { useSqlEditorStore } from '../../store';

const { Title, Text } = Typography;
const { Sider, Content } = Layout;
const { Option } = Select;
const { TabPane } = Tabs;
const { Panel } = Collapse;

// SQL关键词和函数定义
const SQL_KEYWORDS = [
  'SELECT', 'FROM', 'WHERE', 'GROUP BY', 'ORDER BY', 'HAVING', 'JOIN', 'LEFT JOIN', 
  'RIGHT JOIN', 'INNER JOIN', 'OUTER JOIN', 'UNION', 'INSERT', 'UPDATE', 'DELETE',
  'CREATE', 'DROP', 'ALTER', 'TABLE', 'VIEW', 'INDEX', 'DATABASE', 'SCHEMA',
  'DISTINCT', 'COUNT', 'SUM', 'AVG', 'MAX', 'MIN', 'CASE', 'WHEN', 'THEN', 'ELSE', 'END',
  'AND', 'OR', 'NOT', 'IN', 'EXISTS', 'BETWEEN', 'LIKE', 'IS', 'NULL', 'TRUE', 'FALSE'
];

const FLINK_FUNCTIONS = [
  'TUMBLE', 'HOP', 'SESSION', 'OVER', 'ROW_NUMBER', 'RANK', 'DENSE_RANK',
  'LAG', 'LEAD', 'FIRST_VALUE', 'LAST_VALUE', 'PROCTIME', 'ROWTIME'
];

const SqlEditor: React.FC = () => {
  const location = useLocation();
  const editorRef = useRef<any>(null);
  const [isFullscreen, setIsFullscreen] = useState(false);
  const [isExecuting, setIsExecuting] = useState(false);
  const [executionResult, setExecutionResult] = useState<any>(null);
  const [selectedSessionCluster, setSelectedSessionCluster] = useState<string>('');
  const [showSaveModal, setShowSaveModal] = useState(false);
  const [sidebarCollapsed, setSidebarCollapsed] = useState(false);
  
  // 从store获取状态
  const {
    sqlContent,
    setSqlContent,
    currentDraft,
    setCurrentDraft,
    drafts,
    setDrafts
  } = useSqlEditorStore();

  // 模拟数据
  const [sessionClusters] = useState([
    { id: 'cluster-1', name: '开发集群', status: 'RUNNING' },
    { id: 'cluster-2', name: '测试集群', status: 'RUNNING' }
  ]);

  const [catalogData] = useState([
    {
      title: 'default_catalog',
      key: 'default_catalog',
      icon: <DatabaseOutlined />,
      children: [
        {
          title: 'default_database',
          key: 'default_database',
          icon: <FolderOutlined />,
          children: [
            {
              title: 'users',
              key: 'users',
              icon: <TableOutlined />,
              isLeaf: true
            },
            {
              title: 'orders',
              key: 'orders',
              icon: <TableOutlined />,
              isLeaf: true
            }
          ]
        }
      ]
    }
  ]);

  const [functions] = useState([
    { name: 'COUNT', type: 'aggregate', description: '计算行数' },
    { name: 'SUM', type: 'aggregate', description: '求和' },
    { name: 'TUMBLE', type: 'window', description: '滚动窗口' },
    { name: 'HOP', type: 'window', description: '滑动窗口' }
  ]);

  // 初始化SQL内容（从路由状态获取）
  useEffect(() => {
    if (location.state?.initialSql && !sqlContent) {
      setSqlContent(location.state.initialSql);
    }
  }, [location.state, sqlContent, setSqlContent]);

  // 编辑器配置
  const editorOptions = {
    selectOnLineNumbers: true,
    roundedSelection: false,
    readOnly: false,
    cursorStyle: 'line' as const,
    automaticLayout: true,
    theme: 'vs-dark',
    fontSize: 14,
    minimap: { enabled: true },
    scrollBeyondLastLine: false,
    wordWrap: 'on' as const,
    lineNumbers: 'on' as const,
    glyphMargin: true,
    folding: true,
    lineDecorationsWidth: 20,
    lineNumbersMinChars: 3,
    renderLineHighlight: 'all' as const,
  };

  // 编辑器挂载后的回调
  const handleEditorDidMount = (editor: any, monaco: any) => {
    editorRef.current = editor;
    
    // 注册SQL语言支持
    monaco.languages.registerCompletionItemProvider('sql', {
      provideCompletionItems: (model: any, position: any) => {
        const suggestions = [
          ...SQL_KEYWORDS.map((keyword: string) => ({
            label: keyword,
            kind: monaco.languages.CompletionItemKind.Keyword,
            insertText: keyword,
          })),
          ...FLINK_FUNCTIONS.map((func: string) => ({
            label: func,
            kind: monaco.languages.CompletionItemKind.Function,
            insertText: func + '(',
          }))
        ];
        return { suggestions };
      }
    });

    // 设置快捷键
    editor.addCommand(monaco.KeyMod.CtrlCmd | monaco.KeyCode.Enter, () => {
      handleExecuteSQL();
    });

    editor.addCommand(monaco.KeyMod.CtrlCmd | monaco.KeyCode.KeyS, () => {
      handleSaveDraft();
    });

    editor.addCommand(monaco.KeyCode.F11, () => {
      toggleFullscreen();
    });
  };

  // 执行SQL
  const handleExecuteSQL = async () => {
    if (!sqlContent.trim()) {
      message.warning('请输入SQL语句');
      return;
    }

    if (!selectedSessionCluster) {
      message.warning('请选择会话集群');
      return;
    }

    setIsExecuting(true);
    try {
      // 模拟API调用
      await new Promise(resolve => setTimeout(resolve, 2000));
      
      // 模拟执行结果
      const mockResult = {
        success: true,
        data: [
          { id: 1, name: 'Alice', age: 25 },
          { id: 2, name: 'Bob', age: 30 },
          { id: 3, name: 'Charlie', age: 35 }
        ],
        executionTime: '1.23s',
        rowCount: 3
      };
      
      setExecutionResult(mockResult);
      message.success('SQL执行成功');
    } catch (error) {
      message.error('SQL执行失败');
      setExecutionResult({
        success: false,
        error: 'SQL语法错误或连接失败'
      });
    } finally {
      setIsExecuting(false);
    }
  };

  // 保存草稿
  const handleSaveDraft = () => {
    setShowSaveModal(true);
  };

  // 确认保存草稿
  const handleConfirmSave = (values: any) => {
    const newDraft = {
      id: Date.now().toString(),
      name: values.name,
      sqlContent: sqlContent,
      sessionClusterId: selectedSessionCluster,
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString()
    };
    
    setDrafts([...drafts, newDraft]);
    setCurrentDraft(newDraft);
    setShowSaveModal(false);
    message.success('草稿保存成功');
  };

  // 切换全屏
  const toggleFullscreen = () => {
    setIsFullscreen(!isFullscreen);
  };

  // 渲染执行结果
  const renderExecutionResult = () => {
    if (!executionResult) return null;

    if (!executionResult.success) {
      return (
        <Card title="执行错误" size="small">
          <Text type="danger">{executionResult.error}</Text>
        </Card>
      );
    }

    const columns = Object.keys(executionResult.data[0] || {}).map(key => ({
      title: key,
      dataIndex: key,
      key: key,
    }));

    return (
      <Card 
        title={`执行结果 (${executionResult.rowCount} 行, ${executionResult.executionTime})`}
        size="small"
      >
        <Table
          columns={columns}
          dataSource={executionResult.data}
          size="small"
          pagination={{ pageSize: 10 }}
          scroll={{ x: true }}
        />
      </Card>
    );
  };

  // 侧边栏内容
  const sidebarContent = (
    <Tabs defaultActiveKey="catalog" size="small">
      <TabPane tab="目录" key="catalog">
        <Tree
          treeData={catalogData}
          defaultExpandAll
          onSelect={(keys, info) => {
            if (info.node.isLeaf) {
              const tableName = info.node.key as string;
              const insertText = `SELECT * FROM ${tableName} LIMIT 10;`;
              if (editorRef.current) {
                const selection = editorRef.current.getSelection();
                editorRef.current.executeEdits('', [{
                  range: selection,
                  text: insertText
                }]);
                setSqlContent(editorRef.current.getValue());
              }
            }
          }}
        />
      </TabPane>
      
      <TabPane tab="函数" key="functions">
        <Collapse size="small">
          <Panel header="聚合函数" key="aggregate">
            {functions.filter(f => f.type === 'aggregate').map(func => (
              <div key={func.name} style={{ padding: '4px 0' }}>
                <Button 
                  type="link" 
                  size="small"
                  onClick={() => {
                    if (editorRef.current) {
                      const selection = editorRef.current.getSelection();
                      editorRef.current.executeEdits('', [{
                        range: selection,
                        text: func.name + '()'
                      }]);
                      setSqlContent(editorRef.current.getValue());
                    }
                  }}
                >
                  {func.name}
                </Button>
                <br />
                <Text type="secondary" style={{ fontSize: '12px' }}>
                  {func.description}
                </Text>
              </div>
            ))}
          </Panel>
          <Panel header="窗口函数" key="window">
            {functions.filter(f => f.type === 'window').map(func => (
              <div key={func.name} style={{ padding: '4px 0' }}>
                <Button 
                  type="link" 
                  size="small"
                  onClick={() => {
                    if (editorRef.current) {
                      const selection = editorRef.current.getSelection();
                      editorRef.current.executeEdits('', [{
                        range: selection,
                        text: func.name + '()'
                      }]);
                      setSqlContent(editorRef.current.getValue());
                    }
                  }}
                >
                  {func.name}
                </Button>
                <br />
                <Text type="secondary" style={{ fontSize: '12px' }}>
                  {func.description}
                </Text>
              </div>
            ))}
          </Panel>
        </Collapse>
      </TabPane>
      
      <TabPane tab="草稿" key="drafts">
        <Space direction="vertical" style={{ width: '100%' }}>
          <Button 
            type="dashed" 
            icon={<PlusOutlined />} 
            size="small" 
            block
            onClick={handleSaveDraft}
          >
            保存当前草稿
          </Button>
          {drafts.map(draft => (
            <Card 
              key={draft.id}
              size="small"
              title={draft.name}
              extra={
                <Button 
                  type="link" 
                  size="small"
                  onClick={() => {
                    setSqlContent(draft.sqlContent);
                    setCurrentDraft(draft);
                    message.success('草稿已加载');
                  }}
                >
                  加载
                </Button>
              }
            >
              <Text type="secondary" style={{ fontSize: '12px' }}>
                {new Date(draft.createdAt).toLocaleString()}
              </Text>
            </Card>
          ))}
        </Space>
      </TabPane>
    </Tabs>
  );

  return (
    <div style={{ height: isFullscreen ? '100vh' : 'calc(100vh - 112px)' }}>
      <Layout style={{ height: '100%' }}>
        {/* 工具栏 */}
        <div style={{ 
          padding: '12px 16px', 
          background: '#fff', 
          borderBottom: '1px solid #f0f0f0',
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center'
        }}>
          <Space>
            <Title level={4} style={{ margin: 0 }}>SQL编辑器</Title>
            {currentDraft && (
              <Text type="secondary">- {currentDraft.name}</Text>
            )}
          </Space>
          
          <Space>
            <Select
              placeholder="选择会话集群"
              style={{ width: 150 }}
              value={selectedSessionCluster}
              onChange={setSelectedSessionCluster}
            >
              {sessionClusters.map(cluster => (
                <Option key={cluster.id} value={cluster.id}>
                  {cluster.name} ({cluster.status})
                </Option>
              ))}
            </Select>
            
            <Tooltip title="执行SQL (Ctrl+Enter)">
              <Button 
                type="primary" 
                icon={<PlayCircleOutlined />}
                loading={isExecuting}
                onClick={handleExecuteSQL}
              >
                执行
              </Button>
            </Tooltip>
            
            <Tooltip title="保存草稿 (Ctrl+S)">
              <Button 
                icon={<SaveOutlined />}
                onClick={handleSaveDraft}
              >
                保存
              </Button>
            </Tooltip>
            
            <Tooltip title={isFullscreen ? "退出全屏 (F11)" : "全屏 (F11)"}>
              <Button 
                icon={isFullscreen ? <FullscreenExitOutlined /> : <FullscreenOutlined />}
                onClick={toggleFullscreen}
              />
            </Tooltip>
          </Space>
        </div>

        <Layout style={{ height: 'calc(100% - 65px)' }}>
          {/* 侧边栏 */}
          {!sidebarCollapsed && (
            <Sider width={280} style={{ background: '#fff', borderRight: '1px solid #f0f0f0' }}>
              {sidebarContent}
            </Sider>
          )}

          {/* 主内容区 */}
          <Layout>
            <Content style={{ display: 'flex', flexDirection: 'column' }}>
              {/* 编辑器区域 */}
              <div style={{ flex: 1, minHeight: '300px' }}>
                <Editor
                  height="100%"
                  defaultLanguage="sql"
                  value={sqlContent}
                  options={editorOptions}
                  onMount={handleEditorDidMount}
                  onChange={(value) => setSqlContent(value || '')}
                />
              </div>

              {/* 结果区域 */}
              {executionResult && (
                <div style={{ 
                  height: '300px', 
                  borderTop: '1px solid #f0f0f0',
                  overflow: 'auto',
                  padding: '16px'
                }}>
                  {renderExecutionResult()}
                </div>
              )}
            </Content>
          </Layout>
        </Layout>
      </Layout>

      {/* 保存草稿模态框 */}
      <Modal
        title="保存SQL草稿"
        open={showSaveModal}
        onCancel={() => setShowSaveModal(false)}
        footer={null}
      >
        <Form onFinish={handleConfirmSave}>
          <Form.Item
            name="name"
            label="草稿名称"
            rules={[{ required: true, message: '请输入草稿名称' }]}
          >
            <Input placeholder="请输入草稿名称" />
          </Form.Item>
          <Form.Item>
            <Space>
              <Button type="primary" htmlType="submit">
                保存
              </Button>
              <Button onClick={() => setShowSaveModal(false)}>
                取消
              </Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default SqlEditor;