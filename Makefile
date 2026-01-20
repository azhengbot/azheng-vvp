# 阿正Flink开发平台 Makefile

.PHONY: help clean build test package docker-build docker-push k8s-deploy k8s-undeploy dev-setup dev-start dev-stop

# 默认目标
help:
	@echo "阿正Flink开发平台构建工具"
	@echo ""
	@echo "可用命令:"
	@echo "  help          显示此帮助信息"
	@echo "  clean         清理构建产物"
	@echo "  build         编译项目"
	@echo "  test          运行测试"
	@echo "  package       打包项目"
	@echo "  docker-build  构建Docker镜像"
	@echo "  docker-push   推送Docker镜像"
	@echo "  k8s-deploy    部署到Kubernetes"
	@echo "  k8s-undeploy  从Kubernetes卸载"
	@echo "  dev-setup     设置开发环境"
	@echo "  dev-start     启动开发环境"
	@echo "  dev-stop      停止开发环境"

# 项目变量
PROJECT_NAME := flink-platform
VERSION := 1.0.0-SNAPSHOT
REGISTRY := ghcr.io/azheng
NAMESPACE := flink-platform

# Maven目标
clean:
	@echo "清理项目..."
	mvn clean

build:
	@echo "编译项目..."
	mvn compile

test:
	@echo "运行测试..."
	mvn test

package:
	@echo "打包项目..."
	mvn package -DskipTests

# Docker目标
docker-build: package
	@echo "构建Docker镜像..."
	docker-compose build

docker-push: docker-build
	@echo "推送Docker镜像..."
	@for service in auth-service core-service job-service monitoring-service catalog-service deployment-service gateway frontend; do \
		docker tag $(PROJECT_NAME)/$$service:$(VERSION) $(REGISTRY)/$(PROJECT_NAME)-$$service:$(VERSION); \
		docker push $(REGISTRY)/$(PROJECT_NAME)-$$service:$(VERSION); \
	done

# Kubernetes目标
k8s-deploy:
	@echo "部署到Kubernetes..."
	kubectl apply -f k8s/namespace.yaml
	kubectl apply -f k8s/configmap.yaml
	kubectl apply -f k8s/postgres.yaml
	kubectl apply -f k8s/redis.yaml
	kubectl wait --for=condition=ready pod -l app=postgres -n $(NAMESPACE) --timeout=300s
	kubectl wait --for=condition=ready pod -l app=redis -n $(NAMESPACE) --timeout=300s
	kubectl apply -f k8s/flink-cluster.yaml
	kubectl wait --for=condition=ready pod -l app=flink,component=jobmanager -n $(NAMESPACE) --timeout=300s
	kubectl apply -f k8s/services.yaml
	kubectl apply -f k8s/monitoring.yaml
	@echo "部署完成!"

k8s-undeploy:
	@echo "从Kubernetes卸载..."
	kubectl delete namespace $(NAMESPACE) --ignore-not-found=true
	@echo "卸载完成!"

k8s-status:
	@echo "Kubernetes状态:"
	kubectl get all -n $(NAMESPACE)

# 开发环境目标
dev-setup:
	@echo "设置开发环境..."
	./scripts/setup-dev.sh

dev-start:
	@echo "启动开发环境..."
	docker-compose up -d

dev-stop:
	@echo "停止开发环境..."
	docker-compose down

dev-logs:
	@echo "查看开发环境日志..."
	docker-compose logs -f

dev-status:
	@echo "开发环境状态:"
	docker-compose ps

# 前端目标
frontend-install:
	@echo "安装前端依赖..."
	cd flink-platform-frontend && npm install

frontend-dev:
	@echo "启动前端开发服务器..."
	cd flink-platform-frontend && npm run dev

frontend-build:
	@echo "构建前端..."
	cd flink-platform-frontend && npm run build

frontend-lint:
	@echo "检查前端代码..."
	cd flink-platform-frontend && npm run lint

# 工具目标
format:
	@echo "格式化代码..."
	mvn spotless:apply

lint:
	@echo "检查代码质量..."
	mvn spotless:check

security-scan:
	@echo "安全扫描..."
	mvn org.owasp:dependency-check-maven:check

# 完整构建流程
all: clean build test package docker-build

# CI/CD目标
ci: clean build test package

cd: ci docker-build docker-push