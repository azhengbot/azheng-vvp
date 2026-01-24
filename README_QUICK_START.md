# 🚀 快速启动指南

## 本地开发调试模式

### 1. 启动基础设施服务

```bash
# 启动 PostgreSQL, Redis, MinIO, Flink (Docker)
./scripts/start-dev-infrastructure.sh
```

**等待所有服务启动完成** (首次启动需要下载镜像，可能需要几分钟)

### 2. 启动后端服务 (本地调试)

#### 方式一：IDE 启动 (推荐调试)

1. **IntelliJ IDEA**:
   - 右键点击 `flink-platform-auth-service/src/main/java/com/azheng/flink/platform/auth/AuthServiceApplication.java`
   - 选择 "Debug 'AuthServiceApplication'" 
   - 设置环境变量: `SPRING_PROFILES_ACTIVE=dev`

2. **VS Code**:
   - 使用 Java Extension Pack
   - 在 `AuthServiceApplication.java` 中按 F5 调试

#### 方式二：命令行启动

```bash
# 编译项目
mvn clean compile -pl flink-platform-auth-service

# 启动认证服务
cd flink-platform-auth-service
mvn spring-boot:run -Dspring-boot.run.profiles=dev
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

## 🎯 访问地址

| 服务 | 地址 | 说明 |
|------|------|------|
| **前端应用** | http://localhost:5173 | React 应用 |
| **认证服务 API** | http://localhost:8081 | Spring Boot 后端 |
| **Swagger 文档** | http://localhost:8081/swagger-ui.html | API 文档 |
| **Flink Web UI** | http://localhost:8087 | Flink 集群管理 |
| **MinIO Console** | http://localhost:9001 | 对象存储管理 |

## 🧪 测试功能

1. **访问前端**: http://localhost:5173
2. **注册新用户**: 
   - 用户名: `testuser`
   - 邮箱: `test@example.com`
   - 密码: `password123`
3. **登录测试**: 使用注册的账号登录
4. **API 测试**: 访问 http://localhost:8081/swagger-ui.html

## 🔧 调试技巧

### 后端调试
- **断点调试**: 在 IDE 中设置断点
- **日志查看**: 控制台会显示详细的 DEBUG 日志
- **API 测试**: 使用 Swagger UI 测试 API

### 前端调试
- **浏览器开发者工具**: F12 查看网络请求和控制台
- **热重载**: 修改代码自动刷新页面

### 数据库调试
- **连接信息**:
  - Host: `localhost:5432`
  - Database: `flink_platform_dev`
  - Username: `flink_user`
  - Password: `flink_password`

## 🛑 停止服务

```bash
# 停止基础设施服务
./scripts/stop-dev-infrastructure.sh

# 停止后端服务: 在 IDE 中停止或 Ctrl+C
# 停止前端服务: Ctrl+C
```

## ❗ 常见问题

1. **端口被占用**: 
   ```bash
   lsof -i :8081  # 查看端口占用
   kill -9 <PID>  # 杀死进程
   ```

2. **数据库连接失败**: 确保 Docker 服务正在运行

3. **前端无法连接后端**: 检查后端服务是否在 8081 端口启动

4. **Docker 服务启动慢**: 首次启动需要下载镜像，请耐心等待

## 📚 更多信息

详细的开发指南请查看: [docs/LOCAL_DEVELOPMENT.md](docs/LOCAL_DEVELOPMENT.md)