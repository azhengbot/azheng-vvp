#!/bin/bash
# Docker启动脚本

set -e

# 等待数据库就绪
if [ -n "$DATABASE_HOST" ]; then
    echo "等待数据库就绪..."
    while ! nc -z $DATABASE_HOST ${DATABASE_PORT:-5432}; do
        echo "数据库连接中..."
        sleep 2
    done
    echo "数据库已就绪!"
fi

# 等待Redis就绪
if [ -n "$REDIS_HOST" ]; then
    echo "等待Redis就绪..."
    while ! nc -z $REDIS_HOST ${REDIS_PORT:-6379}; do
        echo "Redis连接中..."
        sleep 2
    done
    echo "Redis已就绪!"
fi

# 设置JVM参数
export JAVA_OPTS="${JAVA_OPTS} -Xmx${JVM_MAX_HEAP:-1g}"
export JAVA_OPTS="${JAVA_OPTS} -Xms${JVM_MIN_HEAP:-512m}"
export JAVA_OPTS="${JAVA_OPTS} -XX:+UseG1GC"
export JAVA_OPTS="${JAVA_OPTS} -XX:+PrintGCDetails"
export JAVA_OPTS="${JAVA_OPTS} -Djava.security.egd=file:/dev/./urandom"

# 设置Spring Profile
export SPRING_PROFILES_ACTIVE="${SPRING_PROFILES_ACTIVE:-docker}"

echo "启动应用程序..."
echo "JVM参数: $JAVA_OPTS"
echo "Spring Profile: $SPRING_PROFILES_ACTIVE"

# 启动应用
exec "$@"