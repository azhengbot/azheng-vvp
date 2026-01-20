# 阿正Flink开发平台

企业级Apache Flink开发和管理平台，提供完整的Flink作业生命周期管理功能。

## 🚀 快速开始

### 前置要求

- Java 17+
- Maven 3.6+
- Docker & Docker Compose
- Node.js 18+ (前端开发)
- Kubernetes 1.28+ (生产部署)

### 开发环境设置

1. **克隆项目**
   ```bash
   git clone <repository-url>
   cd flink-platform
   ```

2. **设置开发环境**
   ```bash
   make dev-setup
   ```

3. **启动基础服务**
   ```bash
   make dev-start
   ```

4. **启动应用服务**
   ```bash
   # 启动认证服务
   mvn spring-boot:run -pl flink-platform-auth-service
   
   # 启动核心服务
   mvn spring-boot:run -pl flink-platform-core-service
   
   # 启动作业服务
   mvn spring-boot:run -pl flink-platform-job-service
   ```

5. **启动前端**
   ```bash
   cd flink-platform-frontend
   npm install
   npm run dev
   ```

### 使用Docker Compose

```bash
# 构建并启动所有服务
make docker-build
make dev-start

# 查看服务状态
make dev-status

# 查看日志
make dev-logs

# 停止服务
make dev-stop
```

## 📋 项目结构

```
flink-platform/
├── flink-platform-common/          # 通用组件
├── flink-platform-auth-service/    # 认证授权服务
├── flink-platform-core-service/    # 核心API服务
├── flink-platform-job-service/     # 作业管理服务
├── flink-platform-monitoring-service/ # 监控服务
├── flink-platform-catalog-service/ # 目录服务
├── flink-platform-deployment-service/ # 部署服务
├── flink-platform-gateway/         # API网关
├── flink-platform-frontend/        # 前端应用
├── k8s/                            # Kubernetes配置
├── scripts/                        # 构建脚本
└── docker-compose.yml             # Docker Compose配置
```

## 🏗️ 架构概览

### 微服务架构

- **认证服务**: JWT认证、RBAC权限控制
- **核心服务**: 工作空间、用户管理
- **作业服务**: Flink作业生命周期管理
- **监控服务**: 指标收集、告警管理
- **目录服务**: 元数据管理、连接器配置
- **部署服务**: Kubernetes集成、资源管理
- **API网关**: 路由、负载均衡、安全

### 技术栈

**后端**
- Java 17 + Spring Boot 3
- Spring Security + JWT
- Spring Data JPA + PostgreSQL
- Redis (缓存/会话)
- Apache Flink 1.18

**前端**
- React 18 + TypeScript
- Ant Design + Monaco Editor
- React Query + Zustand
- Vite (构建工具)

**基础设施**
- Kubernetes + Docker
- Prometheus + Grafana
- ELK Stack (日志)
- MinIO (对象存储)

## 🛠️ 开发指南

### 构建命令

```bash
# 清理项目
make clean

# 编译项目
make build

# 运行测试
make test

# 打包项目
make package

# 完整构建
make all
```

### Docker命令

```bash
# 构建镜像
make docker-build

# 推送镜像
make docker-push
```

### Kubernetes部署

```bash
# 部署到K8s
make k8s-deploy

# 查看状态
make k8s-status

# 卸载
make k8s-undeploy
```

### 前端开发

```bash
# 安装依赖
make frontend-install

# 启动开发服务器
make frontend-dev

# 构建生产版本
make frontend-build

# 代码检查
make frontend-lint
```

## 🔧 配置说明

### 环境变量

复制 `.env.example` 为 `.env` 并根据需要修改配置：

```bash
cp .env.example .env
```

### 数据库初始化

数据库初始化脚本位于 `scripts/init-db.sql`，包含：
- 数据库schema创建
- 基础数据初始化
- 索引创建

### Kubernetes配置

Kubernetes配置文件位于 `k8s/` 目录：
- `namespace.yaml`: 命名空间和资源配额
- `postgres.yaml`: PostgreSQL数据库
- `redis.yaml`: Redis缓存
- `flink-cluster.yaml`: Flink集群
- `services.yaml`: 应用服务
- `monitoring.yaml`: 监控组件
- `configmap.yaml`: 配置文件

## 📊 监控和日志

### Prometheus指标

访问 `http://localhost:9090` 查看Prometheus控制台

### Grafana仪表板

访问 `http://localhost:3000` 查看Grafana仪表板
- 用户名: admin
- 密码: admin123

### 应用日志

```bash
# 查看所有服务日志
make dev-logs

# 查看特定服务日志
docker-compose logs -f auth-service
```

## 🚀 部署指南

### 本地开发部署

```bash
# 启动完整开发环境
make dev-setup
make dev-start
```

### Kubernetes生产部署

```bash
# 部署到Kubernetes
make k8s-deploy

# 验证部署
kubectl get pods -n flink-platform
```

### 服务访问

- **前端应用**: http://localhost:3000
- **API网关**: http://localhost:8080
- **Flink Web UI**: http://localhost:8087
- **Prometheus**: http://localhost:9090
- **Grafana**: http://localhost:3000

## 🧪 测试

### 运行测试

```bash
# 运行所有测试
make test

# 运行特定模块测试
mvn test -pl flink-platform-auth-service
```

### 集成测试

使用TestContainers进行集成测试，自动启动PostgreSQL和Redis容器。

## 📝 API文档

启动服务后访问Swagger UI：
- 认证服务: http://localhost:8081/swagger-ui.html
- 核心服务: http://localhost:8082/swagger-ui.html
- 作业服务: http://localhost:8083/swagger-ui.html

## 🤝 贡献指南

1. Fork项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 打开Pull Request

## 📄 许可证

本项目采用MIT许可证 - 查看 [LICENSE](LICENSE) 文件了解详情。

## 🆘 故障排除

### 常见问题

1. **数据库连接失败**
   - 检查PostgreSQL是否启动
   - 验证连接配置

2. **Redis连接失败**
   - 检查Redis是否启动
   - 验证端口配置

3. **Flink作业提交失败**
   - 检查Flink集群状态
   - 验证JobManager连接

4. **前端无法访问API**
   - 检查API网关状态
   - 验证代理配置

### 获取帮助

- 查看项目Wiki
- 提交Issue
- 联系维护者，提供完整的Flink作业生命周期管理功能。

## 功能特性

- 🚀 **SQL编辑器**: 基于Monaco Editor的强大SQL开发环境
- 🔧 **作业管理**: 完整的Flink作业生命周期管理
- 📊 **实时监控**: 作业指标监控和日志聚合
- 🏗️ **会话集群**: 交互式开发和测试环境
- 🔐 **企业安全**: JWT认证、RBAC权限控制、多租户支持
- ☸️ **云原生**: Kubernetes原生集成，容器化部署
- 🎯 **微服务**: 模块化架构，独立扩展

## 技术栈

### 后端
- Java 17 + Spring Boot 3
- Apache Flink 1.18
- PostgreSQL 15 + Redis 7
- Spring Security + JWT
- Maven 3.9

### 前端
- React 18 + TypeScript
- Ant Design + Monaco Editor
- Vite + React Query
- Zustand状态管理

### 基础设施
- Kubernetes 1.28
- Docker + Docker Compose
- GitHub Actions CI/CD
- Prometheus + Grafana

## 快速开始

### 前置要求

- Java 17+
- Maven 3.6+
- Node.js 18+
- Docker & Docker Compose
- Kubernetes (可选)

### 本地开发

1. **克隆项目**
```bash
git clone <repository-url>
cd flink-platform
```

2. **构建项目**
```bash
chmod +x scripts/build.sh
./scripts/build.sh
```

3. **启动服务**
```bash
docker-compose up -d
```

4. **访问应用**
- 前端界面: http://localhost:3000
- API网关: http://localhost:8080
- Flink WebUI: http://localhost:8087

### Kubernetes部署

1. **部署到K8s集群**
```bash
chmod +x scripts/deploy.sh
./scripts/deploy.sh k8s
```

2. **检查部署状态**
```bash
kubectl get pods -n flink-platform
kubectl get services -n flink-platform
```

## 项目结构

```
flink-platform/
├── flink-platform-common/          # 通用组件
├── flink-platform-auth-service/    # 认证服务
├── flink-platform-core-service/    # 核心API服务
├── flink-platform-job-service/     # 作业管理服务
├── flink-platform-monitoring-service/ # 监控服务
├── flink-platform-catalog-service/ # 目录服务
├── flink-platform-deployment-service/ # 部署服务
├── flink-platform-gateway/         # API网关
├── flink-platform-frontend/        # 前端应用
├── k8s/                            # Kubernetes配置
├── scripts/                        # 构建和部署脚本
├── docker-compose.yml              # Docker Compose配置
└── README.md
```

## 开发指南

### 添加新服务

1. 创建新的Maven模块
2. 继承父POM配置
3. 添加Spring Boot启动类
4. 配置Docker构建
5. 更新docker-compose.yml
6. 添加Kubernetes配置

### 数据库迁移

使用Flyway进行数据库版本管理：

```bash
mvn flyway:migrate
```

### 运行测试

```bash
# 运行所有测试
mvn test

# 运行特定模块测试
mvn test -pl flink-platform-core-service
```

## API文档

启动服务后访问Swagger文档：
- http://localhost:8080/swagger-ui.html

## 监控和日志

- **Prometheus指标**: http://localhost:8080/actuator/prometheus
- **健康检查**: http://localhost:8080/actuator/health
- **应用信息**: http://localhost:8080/actuator/info

## 贡献指南

1. Fork项目
2. 创建功能分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 创建Pull Request

## 许可证

本项目采用MIT许可证 - 查看 [LICENSE](LICENSE) 文件了解详情。

## 联系方式

- 项目维护者: 阿正
- 邮箱: azheng@example.com
- 项目地址: https://github.com/azheng/flink-platform