#!/bin/bash
# 项目状态检查脚本

set -e

echo "=== 阿正Flink开发平台项目状态 ==="
echo ""

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 检查工具函数
check_command() {
    if command -v $1 &> /dev/null; then
        echo -e "${GREEN}✓${NC} $1 已安装"
        $1 --version | head -1
    else
        echo -e "${RED}✗${NC} $1 未安装"
    fi
}

# 1. 检查开发环境
echo -e "${BLUE}1. 开发环境检查${NC}"
echo "----------------------------------------"
check_command java
check_command mvn
check_command docker
check_command docker-compose
check_command kubectl
check_command node
check_command npm
echo ""

# 2. 检查项目结构
echo -e "${BLUE}2. 项目结构检查${NC}"
echo "----------------------------------------"

modules=(
    "flink-platform-common"
    "flink-platform-auth-service"
    "flink-platform-core-service"
    "flink-platform-job-service"
    "flink-platform-monitoring-service"
    "flink-platform-catalog-service"
    "flink-platform-deployment-service"
    "flink-platform-gateway"
    "flink-platform-frontend"
)

for module in "${modules[@]}"; do
    if [ -d "$module" ] && [ -f "$module/pom.xml" ]; then
        echo -e "${GREEN}✓${NC} $module"
    else
        echo -e "${RED}✗${NC} $module (缺少目录或pom.xml)"
    fi
done
echo ""

# 3. 检查配置文件
echo -e "${BLUE}3. 配置文件检查${NC}"
echo "----------------------------------------"

config_files=(
    "pom.xml:Maven父项目配置"
    "docker-compose.yml:Docker Compose配置"
    "Dockerfile:Docker镜像配置"
    "Makefile:构建工具配置"
    ".env.example:环境变量示例"
    "k8s/namespace.yaml:Kubernetes命名空间"
    "k8s/services.yaml:Kubernetes服务"
    "k8s/flink-cluster.yaml:Flink集群配置"
    "k8s/postgres.yaml:PostgreSQL配置"
    "k8s/redis.yaml:Redis配置"
    "k8s/configmap.yaml:配置映射"
    "k8s/monitoring.yaml:监控配置"
    ".github/workflows/ci.yml:CI流水线"
    ".github/workflows/pr.yml:PR流水线"
    ".github/workflows/release.yml:发布流水线"
)

for config in "${config_files[@]}"; do
    file=$(echo $config | cut -d: -f1)
    desc=$(echo $config | cut -d: -f2)
    
    if [ -f "$file" ]; then
        echo -e "${GREEN}✓${NC} $desc ($file)"
    else
        echo -e "${RED}✗${NC} $desc ($file)"
    fi
done
echo ""

# 4. 检查Maven配置
echo -e "${BLUE}4. Maven配置检查${NC}"
echo "----------------------------------------"
if mvn validate -q 2>/dev/null; then
    echo -e "${GREEN}✓${NC} Maven配置有效"
else
    echo -e "${RED}✗${NC} Maven配置无效"
fi

# 检查依赖
echo "检查依赖解析..."
if mvn dependency:resolve -q 2>/dev/null; then
    echo -e "${GREEN}✓${NC} 依赖解析成功"
else
    echo -e "${YELLOW}⚠${NC} 依赖解析可能有问题"
fi
echo ""

# 5. 检查Docker环境
echo -e "${BLUE}5. Docker环境检查${NC}"
echo "----------------------------------------"
if docker info &> /dev/null; then
    echo -e "${GREEN}✓${NC} Docker守护进程运行中"
    
    # 检查Docker Compose
    if docker-compose version &> /dev/null; then
        echo -e "${GREEN}✓${NC} Docker Compose可用"
        
        # 检查是否有运行的容器
        if docker-compose ps | grep -q "Up"; then
            echo -e "${GREEN}✓${NC} 有运行中的容器"
            docker-compose ps
        else
            echo -e "${YELLOW}⚠${NC} 没有运行中的容器"
        fi
    else
        echo -e "${RED}✗${NC} Docker Compose不可用"
    fi
else
    echo -e "${RED}✗${NC} Docker守护进程未运行"
fi
echo ""

# 6. 检查Kubernetes环境
echo -e "${BLUE}6. Kubernetes环境检查${NC}"
echo "----------------------------------------"
if kubectl cluster-info &> /dev/null; then
    echo -e "${GREEN}✓${NC} Kubernetes集群可访问"
    
    # 检查命名空间
    if kubectl get namespace flink-platform &> /dev/null; then
        echo -e "${GREEN}✓${NC} flink-platform命名空间存在"
        kubectl get pods -n flink-platform 2>/dev/null || echo "命名空间中没有Pod"
    else
        echo -e "${YELLOW}⚠${NC} flink-platform命名空间不存在"
    fi
else
    echo -e "${YELLOW}⚠${NC} Kubernetes集群不可访问"
fi
echo ""

# 7. 检查前端环境
echo -e "${BLUE}7. 前端环境检查${NC}"
echo "----------------------------------------"
if [ -f "flink-platform-frontend/package.json" ]; then
    echo -e "${GREEN}✓${NC} package.json存在"
    
    cd flink-platform-frontend
    if [ -d "node_modules" ]; then
        echo -e "${GREEN}✓${NC} node_modules存在"
    else
        echo -e "${YELLOW}⚠${NC} node_modules不存在，需要运行 npm install"
    fi
    
    if [ -f "package-lock.json" ]; then
        echo -e "${GREEN}✓${NC} package-lock.json存在"
    else
        echo -e "${YELLOW}⚠${NC} package-lock.json不存在"
    fi
    cd ..
else
    echo -e "${RED}✗${NC} package.json不存在"
fi
echo ""

# 8. 生成项目摘要
echo -e "${BLUE}8. 项目摘要${NC}"
echo "----------------------------------------"
echo "项目名称: 阿正Flink开发平台"
echo "版本: 1.0.0-SNAPSHOT"
echo "Java版本: 17+"
echo "Spring Boot版本: 3.2.1"
echo "Flink版本: 1.18.0"
echo "模块数量: ${#modules[@]}"
echo ""

# 9. 快速启动指南
echo -e "${BLUE}9. 快速启动指南${NC}"
echo "----------------------------------------"
echo "开发环境设置:"
echo "  make dev-setup"
echo ""
echo "启动基础服务:"
echo "  make dev-start"
echo ""
echo "构建项目:"
echo "  make build"
echo ""
echo "运行测试:"
echo "  make test"
echo ""
echo "健康检查:"
echo "  ./scripts/health-check.sh local"
echo ""

echo -e "${GREEN}项目状态检查完成!${NC}"