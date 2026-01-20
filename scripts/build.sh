#!/bin/bash
# 构建脚本

set -e

echo "开始构建阿正Flink开发平台..."

# 检查Java版本
java -version
if [ $? -ne 0 ]; then
    echo "错误: 需要Java 17或更高版本"
    exit 1
fi

# 检查Maven版本
mvn -version
if [ $? -ne 0 ]; then
    echo "错误: 需要Maven 3.6或更高版本"
    exit 1
fi

# 清理并编译
echo "清理项目..."
mvn clean

echo "编译项目..."
mvn compile

echo "运行测试..."
mvn test

echo "打包项目..."
mvn package -DskipTests

echo "构建Docker镜像..."
docker-compose build

echo "构建完成!"
echo "使用 'docker-compose up' 启动服务"