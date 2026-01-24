#!/bin/bash

# 启动开发环境基础设施服务
echo "🚀 启动开发环境基础设施服务..."

# 检查 Docker 是否运行
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker 未运行，请先启动 Docker"
    exit 1
fi

# 启动基础设施服务
echo "📦 启动 PostgreSQL, Redis, MinIO 和 Flink..."
docker-compose -f docker-compose.dev.yml up -d

# 等待服务启动
echo "⏳ 等待服务启动..."
sleep 10

# 检查服务状态
echo "🔍 检查服务状态..."
docker-compose -f docker-compose.dev.yml ps

echo ""
echo "✅ 开发环境基础设施启动完成！"
echo ""
echo "📋 服务访问地址："
echo "  - PostgreSQL: localhost:5432"
echo "  - Redis: localhost:6379"
echo "  - MinIO Console: http://localhost:9001 (minioadmin/minioadmin123)"
echo "  - Flink Web UI: http://localhost:8087"
echo ""
echo "🔧 现在可以在 IDE 中启动 Spring Boot 应用进行调试了"
echo ""
echo "💡 停止服务命令: docker-compose -f docker-compose.dev.yml down"