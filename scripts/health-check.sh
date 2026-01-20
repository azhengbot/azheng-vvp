#!/bin/bash
# 健康检查脚本

set -e

ENVIRONMENT=${1:-local}
TIMEOUT=${2:-30}

echo "开始健康检查 - 环境: $ENVIRONMENT"

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 检查函数
check_service() {
    local service_name=$1
    local url=$2
    local expected_status=${3:-200}
    
    echo -n "检查 $service_name... "
    
    if curl -s -o /dev/null -w "%{http_code}" --max-time $TIMEOUT "$url" | grep -q "$expected_status"; then
        echo -e "${GREEN}✓ 正常${NC}"
        return 0
    else
        echo -e "${RED}✗ 异常${NC}"
        return 1
    fi
}

check_tcp_port() {
    local service_name=$1
    local host=$2
    local port=$3
    
    echo -n "检查 $service_name TCP连接... "
    
    if nc -z -w$TIMEOUT "$host" "$port" 2>/dev/null; then
        echo -e "${GREEN}✓ 正常${NC}"
        return 0
    else
        echo -e "${RED}✗ 异常${NC}"
        return 1
    fi
}

# 根据环境设置检查目标
case $ENVIRONMENT in
    "local")
        echo "检查本地开发环境..."
        
        # 基础设施检查
        check_tcp_port "PostgreSQL" "localhost" "5432"
        check_tcp_port "Redis" "localhost" "6379"
        check_tcp_port "MinIO" "localhost" "9000"
        
        # Flink集群检查
        check_service "Flink JobManager" "http://localhost:8087" "200"
        
        # 应用服务检查
        check_service "认证服务" "http://localhost:8081/actuator/health" "200"
        check_service "核心服务" "http://localhost:8082/actuator/health" "200"
        check_service "作业服务" "http://localhost:8083/actuator/health" "200"
        check_service "监控服务" "http://localhost:8084/actuator/health" "200"
        check_service "目录服务" "http://localhost:8085/actuator/health" "200"
        check_service "部署服务" "http://localhost:8086/actuator/health" "200"
        check_service "API网关" "http://localhost:8080/actuator/health" "200"
        check_service "前端应用" "http://localhost:3000" "200"
        ;;
        
    "docker")
        echo "检查Docker Compose环境..."
        
        # 检查容器状态
        echo "检查容器状态..."
        if docker-compose ps | grep -q "Up"; then
            echo -e "${GREEN}✓ 容器正在运行${NC}"
        else
            echo -e "${RED}✗ 部分容器未运行${NC}"
            docker-compose ps
        fi
        
        # 服务健康检查
        check_service "API网关" "http://localhost:8080/actuator/health" "200"
        check_service "前端应用" "http://localhost:3000" "200"
        check_service "Flink JobManager" "http://localhost:8087" "200"
        ;;
        
    "k8s")
        echo "检查Kubernetes环境..."
        
        NAMESPACE="flink-platform"
        
        # 检查命名空间
        if kubectl get namespace $NAMESPACE &>/dev/null; then
            echo -e "${GREEN}✓ 命名空间存在${NC}"
        else
            echo -e "${RED}✗ 命名空间不存在${NC}"
            exit 1
        fi
        
        # 检查Pod状态
        echo "检查Pod状态..."
        kubectl get pods -n $NAMESPACE
        
        # 检查服务状态
        echo "检查服务状态..."
        kubectl get services -n $NAMESPACE
        
        # 检查Ingress
        if kubectl get ingress -n $NAMESPACE &>/dev/null; then
            echo -e "${GREEN}✓ Ingress配置正常${NC}"
            kubectl get ingress -n $NAMESPACE
        else
            echo -e "${YELLOW}⚠ 未配置Ingress${NC}"
        fi
        ;;
        
    *)
        echo -e "${RED}错误: 不支持的环境 '$ENVIRONMENT'${NC}"
        echo "支持的环境: local, docker, k8s"
        exit 1
        ;;
esac

echo ""
echo -e "${GREEN}健康检查完成!${NC}"

# 显示访问信息
case $ENVIRONMENT in
    "local"|"docker")
        echo ""
        echo "服务访问地址:"
        echo "- 前端应用: http://localhost:3000"
        echo "- API网关: http://localhost:8080"
        echo "- Flink Web UI: http://localhost:8087"
        echo "- MinIO控制台: http://localhost:9001"
        ;;
    "k8s")
        echo ""
        echo "获取服务访问地址:"
        echo "kubectl get ingress -n $NAMESPACE"
        ;;
esac