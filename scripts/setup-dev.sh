#!/bin/bash
# 开发环境设置脚本

set -e

echo "设置阿正Flink开发平台开发环境..."

# 检查必要的工具
check_tool() {
    if ! command -v $1 &> /dev/null; then
        echo "错误: $1 未安装"
        exit 1
    fi
}

echo "检查必要工具..."
check_tool java
check_tool mvn
check_tool docker
check_tool docker-compose

# 检查Java版本
JAVA_VERSION=$(java -version 2>&1 | head -1 | cut -d'"' -f2 | sed '/^1\./s///' | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    echo "错误: 需要Java 17或更高版本，当前版本: $JAVA_VERSION"
    exit 1
fi

echo "Java版本检查通过: $JAVA_VERSION"

# 创建必要的目录
echo "创建开发目录..."
mkdir -p logs
mkdir -p data/postgres
mkdir -p data/redis
mkdir -p data/minio

# 设置权限
chmod 755 scripts/*.sh

# 构建项目
echo "构建项目..."
mvn clean compile -q

# 启动开发环境
echo "启动开发环境..."
docker-compose up -d postgres redis minio

# 等待服务启动
echo "等待数据库启动..."
sleep 10

# 检查服务状态
echo "检查服务状态..."
docker-compose ps

echo "开发环境设置完成!"
echo ""
echo "可用服务:"
echo "- PostgreSQL: localhost:5432 (用户: flink_user, 密码: flink_password)"
echo "- Redis: localhost:6379"
echo "- MinIO: localhost:9000 (用户: minioadmin, 密码: minioadmin123)"
echo ""
echo "使用以下命令启动应用服务:"
echo "  mvn spring-boot:run -pl flink-platform-auth-service"
echo "  mvn spring-boot:run -pl flink-platform-core-service"
echo "  mvn spring-boot:run -pl flink-platform-job-service"
echo ""
echo "或者使用Docker Compose启动所有服务:"
echo "  docker-compose up"