# Kotlin API - User CRUD REST API

[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.22-blue.svg)](https://kotlinlang.org/)
[![Ktor](https://img.shields.io/badge/Ktor-2.3.7-orange.svg)](https://ktor.io/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

A production-ready REST API for managing User entities, built with Ktor, Koin, and Exposed ORM. Features comprehensive testing with Kotest, OpenAPI documentation, and >90% test coverage.

## Features

- ✅ **Complete CRUD Operations**: Create, Read, Update, Delete users
- ✅ **Search & Filter**: Query users by first name and/or last name
- ✅ **Data Validation**: Comprehensive input validation with clear error messages
- ✅ **Dependency Injection**: Koin for clean dependency management
- ✅ **Database**: H2 in-memory database with Exposed ORM
- ✅ **Testing**: >90% code coverage with Kotest
- ✅ **Logging**: Structured logging with SLF4J and Logback
- ✅ **Documentation**: OpenAPI 3.0 specification with Swagger UI
- ✅ **Error Handling**: Centralized exception handling with consistent responses

## Tech Stack

- **Language**: Kotlin 1.9.22 (JVM)
- **Framework**: Ktor 2.3.7
- **Dependency Injection**: Koin 3.5.3
- **Database**: H2 2.2.224 (in-memory)
- **ORM**: Exposed 0.46.0
- **Testing**: Kotest 5.8.0, MockK 1.13.8
- **Logging**: SLF4J 2.0.9, Logback 1.4.14
- **Build Tool**: Gradle 8.x with Kotlin DSL

## Quick Start

### Prerequisites

- Java 17 or higher
- Gradle 8.x (or use included wrapper)

### Build and Run

```bash
# Clone the repository
git clone <repository-url>
cd kotlin-api

# Build the project
./gradlew build

# Run tests
./gradlew test

# Generate coverage report
./gradlew jacocoTestReport
# Report available at: build/reports/jacoco/test/html/index.html

# Run the application
./gradlew run
```

The server will start on `http://localhost:8080`

### Run with IntelliJ IDEA

1. Open the project in IntelliJ IDEA
2. Wait for Gradle sync to complete
3. Run `Application.kt` main function
4. Server starts at `http://localhost:8080`

## API Documentation

### Swagger UI

Interactive API documentation available at:
- **Swagger UI**: http://localhost:8080/swagger
- **OpenAPI Spec**: http://localhost:8080/openapi

### Endpoints

#### Create User
```http
POST /users
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Doe",
  "dayOfBirth": "1990-01-15"
}
```

**Response**: `201 Created`
```json
{
  "id": 1,
  "firstName": "John",
  "lastName": "Doe",
  "dayOfBirth": "1990-01-15",
  "createdAt": "2026-01-22T10:30:00Z",
  "updatedAt": "2026-01-22T10:30:00Z"
}
```

#### Get User by ID
```http
GET /users/{id}
```

**Response**: `200 OK`

#### Get All Users
```http
GET /users
```

**Response**: `200 OK` (array of users)

#### Search Users
```http
GET /users?firstName=John&lastName=Doe
```

**Response**: `200 OK` (filtered array)

#### Update User
```http
PUT /users/{id}
Content-Type: application/json

{
  "firstName": "Jane",
  "lastName": "Smith",
  "dayOfBirth": "1990-01-15"
}
```

**Response**: `200 OK`

#### Delete User
```http
DELETE /users/{id}
```

**Response**: `204 No Content`

### Error Responses

All errors return a consistent format:

```json
{
  "error": "ValidationError",
  "message": "First name is required and cannot be blank",
  "timestamp": "2026-01-22T10:30:00Z"
}
```

**Error Types**:
- `ValidationError` (400): Invalid input data
- `UserNotFound` (404): User does not exist
- `InvalidArgument` (400): Malformed request
- `InternalServerError` (500): Unexpected error

## Project Structure

```
kotlin-api/
├── src/
│   ├── main/
│   │   ├── kotlin/com/example/
│   │   │   ├── Application.kt           # Main entry point
│   │   │   ├── models/
│   │   │   │   └── User.kt             # User entity
│   │   │   ├── dto/
│   │   │   │   └── UserDto.kt          # Request/Response DTOs
│   │   │   ├── db/
│   │   │   │   ├── DatabaseConfig.kt   # Database configuration
│   │   │   │   └── UserTable.kt        # Exposed table definition
│   │   │   ├── repositories/
│   │   │   │   ├── UserRepository.kt   # Repository interface
│   │   │   │   └── UserRepositoryImpl.kt
│   │   │   ├── services/
│   │   │   │   ├── UserService.kt      # Service interface
│   │   │   │   └── UserServiceImpl.kt  # Business logic
│   │   │   ├── routes/
│   │   │   │   └── UserRoutes.kt       # API routes
│   │   │   ├── plugins/
│   │   │   │   ├── Serialization.kt    # JSON config
│   │   │   │   ├── Monitoring.kt       # Logging config
│   │   │   │   ├── ErrorHandling.kt    # Exception handling
│   │   │   │   ├── OpenAPI.kt          # API docs
│   │   │   │   └── Routing.kt          # Route registration
│   │   │   ├── di/
│   │   │   │   └── AppModule.kt        # Koin DI modules
│   │   │   └── exceptions/
│   │   │       └── Exceptions.kt       # Custom exceptions
│   │   └── resources/
│   │       ├── logback.xml             # Logging configuration
│   │       └── openapi/
│   │           └── documentation.yaml  # OpenAPI specification
│   └── test/
│       └── kotlin/com/example/
│           ├── models/                 # Unit tests
│           ├── repositories/           # Integration tests
│           ├── services/               # Unit tests with mocks
│           ├── routes/                 # API integration tests
│           ├── di/                     # DI configuration tests
│           └── e2e/                    # End-to-end tests
├── build.gradle.kts                    # Gradle build script
├── settings.gradle.kts
├── gradle.properties
└── README.md
```

## Testing

### Run All Tests
```bash
./gradlew test
```

### Test Coverage
```bash
./gradlew jacocoTestReport
```

Coverage report: `build/reports/jacoco/test/html/index.html`

**Target**: >90% code coverage (enforced by `jacocoTestCoverageVerification`)

### Test Types

1. **Unit Tests**: Models, services with mocked dependencies
2. **Integration Tests**: Repositories with in-memory database
3. **API Tests**: Routes with testApplication
4. **E2E Tests**: Complete user workflows

## Development

### Code Style

This project follows the [Kotlin Coding Conventions](https://kotlinlang.org/docs/coding-conventions.html) and adheres to the project's [CONSTITUTION.md](CONSTITUTION.md).

### Building

```bash
# Clean build
./gradlew clean build

# Build without tests
./gradlew build -x test

# Check code quality
./gradlew check
```

### Database

The application uses H2 in-memory database by default:
- **Mode**: PostgreSQL compatibility
- **Auto-create**: Schema created on startup
- **Persistence**: In-memory (data lost on restart)

To switch to persistent storage, modify `DatabaseConfig.kt`:
```kotlin
Database.connect(
    url = "jdbc:h2:file:./data/userdb",
    driver = "org.h2.Driver"
)
```

## Configuration

### Application Settings

Server configuration in `Application.kt`:
- **Host**: `0.0.0.0`
- **Port**: `8080`

### Logging

Configure logging in `src/main/resources/logback.xml`:
- Console output: `INFO` level
- File output: `logs/application.log`
- Rotation: Daily, 30 days retention

## Architecture

The application follows a layered architecture:

```
Routes (HTTP) → Service (Business Logic) → Repository (Data Access) → Database
```

### Layers

1. **Routes**: HTTP request handling, DTOs, validation
2. **Service**: Business logic, validation rules
3. **Repository**: Database operations, query building
4. **Models**: Domain entities
5. **Database**: Exposed ORM, H2 database

### Dependency Injection

Koin is used for dependency injection with the following modules:
- **Repository Layer**: `UserRepository`
- **Service Layer**: `UserService`

Configuration in `di/AppModule.kt`

## Contributing

1. Follow the coding conventions in [CONSTITUTION.md](CONSTITUTION.md)
2. Write tests for all new features (>90% coverage)
3. Update OpenAPI documentation for API changes
4. Ensure all tests pass: `./gradlew test`
5. Generate coverage report: `./gradlew jacocoTestReport`

## License

This project is licensed under the MIT License.

## Support

For issues and questions, please open an issue on the repository.

---

**Built with ❤️ using Kotlin and Ktor**
