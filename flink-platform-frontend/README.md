# 阿正Flink开发平台 - 前端应用

## 概述

这是阿正Flink开发平台的前端应用，基于React 18 + TypeScript构建，提供完整的Flink作业开发和管理界面。

## 技术栈

- **React 18** - 现代化前端框架
- **TypeScript** - 类型安全的JavaScript
- **Ant Design** - 企业级UI组件库
- **Monaco Editor** - VS Code内核的代码编辑器
- **React Router** - 客户端路由
- **Zustand** - 轻量级状态管理
- **React Query** - 数据获取和缓存
- **Vite** - 快速构建工具

## 主要功能

### 已实现功能

1. **用户认证**
   - 登录/注册界面
   - JWT令牌管理
   - 自动认证检查

2. **应用布局**
   - 响应式侧边栏导航
   - 顶部工具栏
   - 可折叠侧边栏

3. **仪表板**
   - 系统统计概览
   - 用户信息展示
   - 快速操作入口
   - SQL模板库

4. **SQL编辑器**
   - Monaco Editor集成
   - SQL语法高亮
   - 代码自动补全
   - 快捷键支持 (Ctrl+Enter执行, Ctrl+S保存, F11全屏)
   - 会话集群选择
   - SQL草稿管理
   - 数据目录浏览
   - 函数库
   - 执行结果展示

### 页面结构

```
src/
├── components/           # 通用组件
│   ├── Layout/          # 布局组件
│   └── LoginForm.tsx    # 登录表单
├── pages/               # 页面组件
│   ├── Dashboard/       # 仪表板
│   ├── SqlEditor/       # SQL编辑器
│   ├── Deployments/     # 部署管理
│   ├── Monitoring/      # 监控中心
│   ├── Catalog/         # 数据目录
│   └── Connectors/      # 连接器管理
├── services/            # API服务
├── hooks/               # 自定义Hooks
├── store/               # 状态管理
├── types/               # TypeScript类型定义
└── utils/               # 工具函数
```

## 开发指南

### 启动开发服务器

```bash
npm run dev
```

应用将在 http://localhost:5173 启动

### 构建生产版本

```bash
npm run build
```

### 代码检查

```bash
npm run lint
npm run lint:fix
```

## 快捷键

### SQL编辑器快捷键

- `Ctrl+Enter` - 执行SQL
- `Ctrl+S` - 保存草稿
- `F11` - 切换全屏模式

## 状态管理

使用Zustand进行状态管理，主要包括：

- **应用状态** (`useAppStore`)
  - 用户信息
  - 工作空间信息
  - UI状态（侧边栏折叠、主题等）

- **SQL编辑器状态** (`useSqlEditorStore`)
  - SQL内容
  - 选中的会话集群
  - 执行状态
  - 草稿管理

## API集成

使用React Query进行数据获取和缓存：

- 自动重试机制
- 缓存管理
- 后台更新
- 乐观更新

## 响应式设计

- 支持桌面和移动设备
- 自适应布局
- 可折叠侧边栏

## 下一步开发

后续任务将实现：

1. 部署管理界面
2. 监控中心
3. 数据目录管理
4. 连接器配置
5. 系统设置

## 注意事项

- 确保后端API服务在 http://localhost:8080 运行
- Monaco Editor需要网络连接加载语言支持
- 开发时建议使用Chrome DevTools进行调试