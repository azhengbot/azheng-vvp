#!/bin/bash

# 启动前端开发服务器
echo "🎨 启动前端开发服务器..."

cd flink-platform-frontend

# 检查是否已安装依赖
if [ ! -d "node_modules" ]; then
    echo "📦 安装前端依赖..."
    npm install
fi

# 启动开发服务器
echo "🚀 启动 Vite 开发服务器..."
npm run dev