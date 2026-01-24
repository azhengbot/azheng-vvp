#!/bin/bash

# 停止开发环境基础设施服务
echo "🛑 停止开发环境基础设施服务..."

docker-compose -f docker-compose.dev.yml down

echo "✅ 开发环境基础设施已停止"