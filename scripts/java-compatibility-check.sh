#!/bin/bash
# Java版本兼容性检查脚本

set -e

echo "=== Java版本兼容性检查 ==="
echo ""

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 检查Java版本
JAVA_VERSION=$(java -version 2>&1 | head -1 | cut -d'"' -f2 | sed '/^1\./s///' | cut -d'.' -f1)
echo "当前Java版本: $JAVA_VERSION"

if [ "$JAVA_VERSION" -gt 21 ]; then
    echo -e "${YELLOW}⚠ 警告: 您使用的Java版本 ($JAVA_VERSION) 可能与Maven编译器插件不兼容${NC}"
    echo ""
    echo "推荐解决方案:"
    echo "1. 使用Java 17或21 (推荐)"
    echo "2. 或者使用以下环境变量运行Maven:"
    echo ""
    echo -e "${BLUE}export MAVEN_OPTS=\"--add-opens=jdk.compiler/com.sun.tools.javac.code=ALL-UNNAMED --add-opens=jdk.compiler/com.sun.tools.javac.comp=ALL-UNNAMED --add-opens=jdk.compiler/com.sun.tools.javac.file=ALL-UNNAMED --add-opens=jdk.compiler/com.sun.tools.javac.main=ALL-UNNAMED --add-opens=jdk.compiler/com.sun.tools.javac.model=ALL-UNNAMED --add-opens=jdk.compiler/com.sun.tools.javac.parser=ALL-UNNAMED --add-opens=jdk.compiler/com.sun.tools.javac.processing=ALL-UNNAMED --add-opens=jdk.compiler/com.sun.tools.javac.tree=ALL-UNNAMED --add-opens=jdk.compiler/com.sun.tools.javac.util=ALL-UNNAMED --add-opens=jdk.compiler/com.sun.tools.javac.jvm=ALL-UNNAMED\"${NC}"
    echo ""
    echo "然后运行: mvn clean compile"
    echo ""
    
    # 检查是否有SDKMAN
    if command -v sdk &> /dev/null; then
        echo -e "${GREEN}✓ 检测到SDKMAN，您可以使用以下命令安装Java 17:${NC}"
        echo "sdk install java 17.0.9-tem"
        echo "sdk use java 17.0.9-tem"
        echo ""
    fi
    
    # 检查是否有Homebrew (macOS)
    if command -v brew &> /dev/null; then
        echo -e "${GREEN}✓ 检测到Homebrew，您可以使用以下命令安装Java 17:${NC}"
        echo "brew install openjdk@17"
        echo "export JAVA_HOME=\$(brew --prefix openjdk@17)/libexec/openjdk.jdk/Contents/Home"
        echo ""
    fi
    
elif [ "$JAVA_VERSION" -eq 17 ] || [ "$JAVA_VERSION" -eq 21 ]; then
    echo -e "${GREEN}✓ Java版本兼容${NC}"
    
    # 尝试编译测试
    echo "尝试编译测试..."
    if mvn clean compile -pl flink-platform-common -q; then
        echo -e "${GREEN}✓ 编译成功${NC}"
    else
        echo -e "${RED}✗ 编译失败，请检查错误信息${NC}"
        exit 1
    fi
    
else
    echo -e "${RED}✗ Java版本过低，需要Java 17或更高版本${NC}"
    exit 1
fi

echo ""
echo "如果问题仍然存在，请尝试以下步骤:"
echo "1. 清理Maven缓存: rm -rf ~/.m2/repository"
echo "2. 重新编译: mvn clean compile"
echo "3. 或者使用Docker进行构建: make docker-build"