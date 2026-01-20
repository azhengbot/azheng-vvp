# 前端应用Dockerfile
FROM node:18-alpine AS builder
WORKDIR /app

# 复制package文件并安装依赖
COPY package*.json ./
RUN npm ci --only=production

# 复制源代码并构建
COPY . .
RUN npm run build

# 生产阶段 - 使用nginx
FROM nginx:alpine
WORKDIR /usr/share/nginx/html

# 删除默认nginx静态资源
RUN rm -rf ./*

# 复制构建产物
COPY --from=builder /app/dist .

# 复制nginx配置
COPY nginx.conf /etc/nginx/nginx.conf

# 暴露端口
EXPOSE 80

# 启动nginx
CMD ["nginx", "-g", "daemon off;"]