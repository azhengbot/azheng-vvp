# Project Structure & Organization

## Multi-Module Maven Architecture

The project follows a microservices architecture with Maven multi-module structure:

```
flink-platform/
├── pom.xml                              # Parent POM with dependency management
├── flink-platform-common/              # Shared components and entities
├── flink-platform-auth-service/        # Authentication & authorization
├── flink-platform-core-service/        # Core API and workspace management
├── flink-platform-job-service/         # Flink job lifecycle management
├── flink-platform-monitoring-service/  # Metrics and monitoring
├── flink-platform-catalog-service/     # Metadata and connector management
├── flink-platform-deployment-service/  # Kubernetes deployment management
├── flink-platform-gateway/             # API gateway and routing
├── flink-platform-frontend/            # React frontend application
├── k8s/                                # Kubernetes deployment manifests
├── scripts/                            # Build and deployment scripts
└── docs/                               # Documentation
```

## Service Module Structure

Each service follows standard Spring Boot structure:

```
flink-platform-{service-name}/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/azheng/flink/platform/{service}/
│   │   │   ├── {Service}Application.java    # Spring Boot main class
│   │   │   ├── config/                      # Configuration classes
│   │   │   ├── controller/                  # REST controllers
│   │   │   ├── service/                     # Business logic
│   │   │   ├── dto/                         # Data transfer objects
│   │   │   └── security/                    # Security components (auth service)
│   │   └── resources/
│   │       ├── application.yml              # Main configuration
│   │       └── application-{profile}.yml    # Profile-specific config
│   └── test/
│       ├── java/                           # Unit and integration tests
│       └── resources/
│           └── application-test.yml         # Test configuration
└── target/                                 # Build output
```

## Common Module (Shared Components)

The `flink-platform-common` module contains shared components:

```
flink-platform-common/src/main/java/com/azheng/flink/platform/common/
├── entity/                    # JPA entities (User, Workspace, Job, etc.)
├── repository/                # Spring Data JPA repositories
├── dto/                       # Shared DTOs (ApiResponse, etc.)
└── config/                    # Shared configuration (JpaConfig)
```

## Frontend Structure

```
flink-platform-frontend/
├── package.json               # NPM dependencies
├── vite.config.ts            # Vite build configuration
├── tsconfig.json             # TypeScript configuration
├── src/
│   ├── main.tsx              # Application entry point
│   ├── App.tsx               # Root component
│   ├── components/           # React components
│   └── services/             # API service layer
├── dist/                     # Build output
└── node_modules/             # NPM dependencies
```

## Infrastructure Configuration

### Docker Configuration
- `docker-compose.yml`: Production deployment
- `docker-compose.dev.yml`: Development environment
- `Dockerfile`: Multi-stage build for Java services
- `flink-platform-frontend/Dockerfile`: Frontend build

### Kubernetes Manifests (`k8s/`)
- `namespace.yaml`: Namespace and resource quotas
- `postgres.yaml`: PostgreSQL database
- `redis.yaml`: Redis cache
- `flink-cluster.yaml`: Flink JobManager and TaskManager
- `services.yaml`: Application services
- `monitoring.yaml`: Prometheus and Grafana
- `configmap.yaml`: Configuration files

### Scripts (`scripts/`)
- `build.sh`: Build all services
- `deploy.sh`: Deployment automation
- `setup-dev.sh`: Development environment setup
- `start-dev-infrastructure.sh`: Start Docker services
- `stop-dev-infrastructure.sh`: Stop Docker services
- `init-db.sql`: Database initialization

## Package Naming Convention

All Java packages follow the pattern:
```
com.azheng.flink.platform.{service}.{layer}
```

Examples:
- `com.azheng.flink.platform.auth.controller`
- `com.azheng.flink.platform.common.entity`
- `com.azheng.flink.platform.job.service`

## Configuration Management

### Application Profiles
- `application.yml`: Base configuration
- `application-dev.yml`: Development settings
- `application-docker.yml`: Docker container settings
- `application-test.yml`: Test configuration

### Environment Variables
Services use environment variables for external configuration:
- `DATABASE_HOST`, `DATABASE_PORT`: Database connection
- `REDIS_HOST`, `REDIS_PORT`: Redis connection
- `FLINK_JOBMANAGER_HOST`: Flink cluster connection
- `SPRING_PROFILES_ACTIVE`: Active profile

## Database Schema Management

- **Flyway**: Database migration tool
- **Migration Scripts**: Located in `flink-platform-common/src/main/resources/db/migration/`
- **Naming Convention**: `V{version}__{description}.sql`

## Testing Structure

- **Unit Tests**: Co-located with source code using `*Test.java` suffix
- **Integration Tests**: Use TestContainers for database testing
- **Test Configuration**: Separate `application-test.yml` profiles