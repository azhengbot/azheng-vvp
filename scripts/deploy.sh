#!/bin/bash
# 部署脚本

set -e

ENVIRONMENT=${1:-local}
NAMESPACE="flink-platform"

echo "部署阿正Flink开发平台到环境: $ENVIRONMENT"

case $ENVIRONMENT in
    "local")
        echo "启动本地开发环境..."
        docker-compose up -d
        echo "等待服务启动..."
        sleep 30
        echo "检查服务状态..."
        docker-compose ps
        ;;
    "k8s")
        echo "部署到Kubernetes集群..."
        
        # 创建命名空间
        kubectl apply -f k8s/namespace.yaml
        
        # 部署基础设施
        kubectl apply -f k8s/postgres.yaml
        kubectl apply -f k8s/redis.yaml
        
        # 等待数据库就绪
        kubectl wait --for=condition=ready pod -l app=postgres -n $NAMESPACE --timeout=300s
        kubectl wait --for=condition=ready pod -l app=redis -n $NAMESPACE --timeout=300s
        
        # 部署Flink集群
        kubectl apply -f k8s/flink-cluster.yaml
        
        # 等待Flink就绪
        kubectl wait --for=condition=ready pod -l app=flink,component=jobmanager -n $NAMESPACE --timeout=300s
        
        # 部署应用服务
        kubectl apply -f k8s/services.yaml
        
        # 等待服务就绪
        kubectl wait --for=condition=ready pod -l app=auth-service -n $NAMESPACE --timeout=300s
        kubectl wait --for=condition=ready pod -l app=core-service -n $NAMESPACE --timeout=300s
        kubectl wait --for=condition=ready pod -l app=gateway -n $NAMESPACE --timeout=300s
        
        echo "部署完成!"
        echo "获取服务状态:"
        kubectl get pods -n $NAMESPACE
        kubectl get services -n $NAMESPACE
        ;;
    *)
        echo "错误: 不支持的环境 '$ENVIRONMENT'"
        echo "支持的环境: local, k8s"
        exit 1
        ;;
esac

echo "部署完成!"