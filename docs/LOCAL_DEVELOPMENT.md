# 本地开发调试指南

## 概述

本指南介绍如何在本地环境中进行开发和调试，支持断点调试、热重载等开发特性。

## 开发环境架构

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   前端 (本地)    │    │   后端 (本地)    │    │  基础设施(Docker) │
│                │    │                │    │                │
│ React + Vite   │◄──►│ Spring Boot    │◄──►│ PostgreSQL     │
│ localhost:5173 │    │ localhost:8081 │    │ Redis          │
│                │    │                │    │ MinIO          │
└─────────────────┘    └─────────────────┘    │ Flink          │
                                              └─────────────────┘
```

## 快速开始

### 1. 启动基础设施服务

```bash
# 启动 PostgreSQL, Redis, MinIO, Flink
./scripts/start-dev-infrastructure.sh
```

### 2. 启动后端服务（IDE 调试模式）

#### IntelliJ IDEA 配置

1. **创建 Run Configuration**
   - 右键点击 `AuthServiceApplication.java`
   - 选择 "Run 'AuthServiceApplication'"
   - 或者点击 "Debug 'AuthServiceApplication'" 进行调试

2. **配置环境变量**
   - 在 Run Configuration 中设置：
   ```
   SPRING_PROFILES_ACTIVE=dev
   ```

3. **设置 JVM 参数**（可选）
   ```
   -Xmx1g -Xms512m
   -Dspring.profiles.active=dev
   -Dlogging.level.com.azheng.flink.platform=DEBUG
   ```

#### VS Code 配置

创建 `.vscode/launch.json`：

```json
{
    "version": "0.2.0",
    "configurations": [
        {
            "type": "java",
            "name": "Debug Auth Service",
            "request": "launch",
            "mainClass": "com.azheng.flink.platform.auth.AuthServiceApplication",
            "projectName": "flink-platform-auth-service",
            "env": {
                "SPRING_PROFILES_ACTIVE": "dev"
            },
            "vmArgs": "-Xmx1g -Xms512m"
        }
    ]
}
```

### 3. 启动前端服务

```bash
# 启动前端开发服务器
./scripts/start-frontend-dev.sh
```

或者手动启动：

```bash
cd flink-platform-frontend
npm install
npm run dev
```

## 服务端口分配

| 服务 | 端口 | 用途 |
|------|------|------|
| 前端开发服务器 | 5173 | React + Vite 热重载 |
| 认证服务 | 8081 | JWT 认证和用户管理 |
| 核心服务 | 8082 | 工作空间和系统管理 |
| 作业服务 | 8083 | Flink 作业管理 |
| PostgreSQL | 5432 | 主数据库 |
| Redis | 6379 | 缓存和会话 |
| MinIO | 9000/9001 | 对象存储 |
| Flink Web UI | 8087 | Flink 集群管理 |

## 调试技巧

### 1. 后端调试

- **断点调试**: 在 IDE 中设置断点，使用 Debug 模式启动
- **日志调试**: 查看控制台输出，日志级别已设置为 DEBUG
- **API 测试**: 使用 Swagger UI: http://localhost:8081/swagger-ui.html

### 2. 前端调试

- **浏览器开发者工具**: F12 打开，查看网络请求和控制台日志
- **React DevTools**: 安装浏览器扩展进行组件调试
- **热重载**: 修改代码后自动刷新页面

### 3. 数据库调试

连接信息：
```
Host: localhost
Port: 5432
Database: flink_platform_dev
Username: flink_user
Password: flink_password
```

推荐工具：
- DBeaver
- pgAdmin
- IntelliJ IDEA Database Tools

## 常用开发命令

```bash
# 启动基础设施
./scripts/start-dev-infrastructure.sh

# 停止基础设施
./scripts/stop-dev-infrastructure.sh

# 启动前端开发服务器
./scripts/start-frontend-dev.sh

# 编译所有模块
mvn clean compile

# 编译特定模块
mvn clean compile -pl flink-platform-auth-service

# 运行测试
mvn test -pl flink-platform-auth-service

# 查看 Docker 服务状态
docker-compose -f docker-compose.dev.yml ps

# 查看服务日志
docker-compose -f docker-compose.dev.yml logs -f postgres
```

## 开发工作流

1. **启动基础设施**: `./scripts/start-dev-infrastructure.sh`
2. **在 IDE 中启动后端服务** (Debug 模式)
3. **启动前端开发服务器**: `./scripts/start-frontend-dev.sh`
4. **开始开发**:
   - 后端代码修改后，重启 Spring Boot 应用
   - 前端代码修改后，自动热重载
5. **测试 API**: 访问 http://localhost:8081/swagger-ui.html
6. **访问应用**: 访问 http://localhost:5173

## 故障排除

### 常见问题

1. **端口被占用**
   ```bash
   # 查看端口占用
   lsof -i :8081
   # 杀死进程
   kill -9 <PID>
   ```

2. **数据库连接失败**
   - 确保 PostgreSQL 容器正在运行
   - 检查连接配置是否正确

3. **前端无法连接后端**
   - 检查后端服务是否启动
   - 确认端口配置正确

4. **Docker 服务启动失败**
   ```bash
   # 查看详细日志
   docker-compose -f docker-compose.dev.yml logs
   ```

## 生产环境部署

开发完成后，使用以下命令构建和部署：

```bash
# 构建所有服务
mvn clean package

# 启动完整环境
docker-compose up -d
```

## 注意事项

1. **开发环境配置**: 使用 `dev` profile，包含调试友好的配置
2. **数据持久化**: Docker 卷确保数据在容器重启后保持
3. **热重载**: 前端支持热重载，后端需要手动重启
4. **安全配置**: 开发环境使用宽松的安全配置，生产环境需要加强
5. **性能**: 开发环境优化了日志输出和调试体验，可能影响性能