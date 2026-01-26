# Technology Stack & Build System

## Backend Technology Stack

- **Java**: Version 21 (configured in Maven)
- **Spring Boot**: 3.2.1 with Spring Cloud 2023.0.0
- **Apache Flink**: 1.18.0 for stream processing
- **Database**: PostgreSQL 15 with Spring Data JPA
- **Cache**: Redis 7 with Jedis client
- **Security**: Spring Security with JWT authentication
- **Build Tool**: Maven 3.6+ with multi-module structure

## Frontend Technology Stack

- **React**: 18 with TypeScript
- **UI Framework**: Ant Design components
- **Code Editor**: Monaco Editor for SQL editing
- **State Management**: Zustand
- **Data Fetching**: React Query
- **Build Tool**: Vite
- **Development Server**: Runs on port 5173

## Infrastructure & Deployment

- **Containerization**: Docker with Docker Compose
- **Orchestration**: Kubernetes 1.28+
- **Object Storage**: MinIO
- **Monitoring**: Prometheus + Grafana
- **Logging**: ELK Stack
- **CI/CD**: GitHub Actions

## Common Build Commands

### Maven Commands
```bash
# Clean and compile
mvn clean compile

# Run tests
mvn test

# Package without tests
mvn package -DskipTests

# Run specific service
mvn spring-boot:run -pl flink-platform-auth-service

# Run with specific profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Docker Commands
```bash
# Build all services
docker-compose build

# Start development environment
docker-compose up -d

# View logs
docker-compose logs -f

# Stop services
docker-compose down
```

### Development Scripts
```bash
# Setup development environment
./scripts/setup-dev.sh

# Start infrastructure services (PostgreSQL, Redis, MinIO, Flink)
./scripts/start-dev-infrastructure.sh

# Start frontend development server
./scripts/start-frontend-dev.sh

# Stop infrastructure services
./scripts/stop-dev-infrastructure.sh
```

### Makefile Targets
```bash
# Build project
make build

# Run tests
make test

# Package project
make package

# Build Docker images
make docker-build

# Start development environment
make dev-start

# Deploy to Kubernetes
make k8s-deploy
```

## Development Profiles

- **dev**: Local development with debug logging
- **docker**: Docker container deployment
- **prod**: Production deployment

## Port Allocation

| Service | Port | Purpose |
|---------|------|---------|
| Frontend Dev | 5173 | React + Vite hot reload |
| Auth Service | 8081 | JWT authentication |
| Core Service | 8082 | Workspace management |
| Job Service | 8083 | Flink job management |
| API Gateway | 8080 | Route aggregation |
| PostgreSQL | 5432 | Primary database |
| Redis | 6379 | Cache and sessions |
| MinIO | 9000/9001 | Object storage |
| Flink Web UI | 8087 | Flink cluster management |

## Code Quality Tools

- **Lombok**: Reduces boilerplate code
- **MapStruct**: Object mapping
- **Spotless**: Code formatting
- **OWASP Dependency Check**: Security scanning
- **TestContainers**: Integration testing