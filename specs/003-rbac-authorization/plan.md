# Implementation Plan: RBAC Authorization

**Branch**: `003-rbac-authorization` | **Date**: 2026-01-23 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/003-rbac-authorization/spec.md`

## Summary

Implementazione di autorizzazione RBAC (Role-Based Access Control) con autenticazione via header X-User-Code fidato. Il sistema estrae i ruoli dal database in-memory H2, valida i permessi e fornisce endpoint dimostrativi per diversi livelli di accesso (admin, moderator, user). Supporta endpoint pubblici e protetti con gestione completa degli errori di autenticazione (401) e autorizzazione (403).

## Technical Context

**Language/Version**: Kotlin 1.9.22 (JVM)  
**Primary Dependencies**: Ktor 2.3.7, Koin 3.5.3, Exposed 0.46.0  
**Storage**: H2 in-memory database (existing)  
**Testing**: Kotest 5.8.0  
**Target Platform**: Windows (non vincolata)  
**Project Type**: REST API  
**Performance Goals**: Role lookup < 50ms  
**Constraints**: Session-less design, external authentication trust  
**Scale/Scope**: In-memory database, suitable for demonstration and small-scale deployments

## Architecture Decisions

### Authentication Strategy
- **Trusted Header Pattern**: Accept X-User-Code header as authoritative source of identity
- **Format Validation Only**: No cryptographic validation (trusted external auth system)
- **Stateless Design**: No session management or token caching

### Authorization Model
- **OR-based Role Requirements**: User needs ANY ONE of the required roles to access endpoint
- **No Role Hierarchy**: Roles are independent (admin doesn't inherit user permissions)
- **Fail-Secure Default**: Database errors or missing roles result in access denial

### Database Design
- **Roles Table**: Stores available role definitions (name, description)
- **UserRoles Table**: Many-to-many mapping between users and roles
- **Case-Insensitive Comparison**: Role names stored as-is but compared case-insensitively
- **Unique Constraints**: Prevent duplicate role assignments

### Ktor Integration
- **Authentication Plugin**: Use Ktor's authentication DSL for header validation
- **Route Authorization**: Custom extension function for role-based route protection
- **Status Pages**: Proper HTTP status codes (401 vs 403)

## Project Structure

### Documentation (this feature)

```text
specs/003-rbac-authorization/
├── spec.md              # Feature specification
├── plan.md              # This file (implementation plan)
├── tasks.md             # Detailed task breakdown
└── checklists/
    └── requirements.md  # Specification validation checklist
```

### Source Code Structure

```text
src/main/kotlin/com/example/
├── Application.kt                    # [MODIFY] Add authentication configuration
├── models/
│   ├── User.kt                       # [EXISTING] User entity
│   ├── Role.kt                       # [NEW] Role entity
│   └── UserRole.kt                   # [NEW] User-role mapping entity
├── db/
│   ├── DatabaseConfig.kt             # [MODIFY] Add new tables to schema
│   ├── UserTable.kt                  # [EXISTING] User table definition
│   ├── RoleTable.kt                  # [NEW] Role table definition
│   └── UserRoleTable.kt              # [NEW] User-role mapping table
├── repositories/
│   ├── UserRepository.kt             # [EXISTING] User data access
│   ├── RoleRepository.kt             # [NEW] Role data access interface
│   └── RoleRepositoryImpl.kt         # [NEW] Role data access implementation
├── services/
│   ├── UserService.kt                # [EXISTING] User business logic
│   ├── AuthorizationService.kt       # [NEW] Authorization logic interface
│   └── AuthorizationServiceImpl.kt   # [NEW] Authorization logic implementation
├── plugins/
│   ├── Routing.kt                    # [MODIFY] Add role management and demo routes
│   ├── Authentication.kt             # [NEW] Configure authentication
│   └── Authorization.kt              # [NEW] Authorization middleware and helpers
├── routes/
│   ├── UserRoutes.kt                 # [EXISTING] User CRUD endpoints
│   ├── RoleRoutes.kt                 # [NEW] Role management endpoints
│   └── DemoRoutes.kt                 # [NEW] Demonstration endpoints for RBAC
├── dto/
│   ├── UserDto.kt                    # [EXISTING] User DTOs
│   ├── RoleDto.kt                    # [NEW] Role DTOs
│   └── UserRoleDto.kt                # [NEW] User-role assignment DTOs
├── di/
│   └── AppModule.kt                  # [MODIFY] Register new services and repositories
└── exceptions/
    └── Exceptions.kt                 # [MODIFY] Add authorization exceptions

src/test/kotlin/com/example/
├── models/
│   ├── UserTest.kt                   # [EXISTING] User model tests
│   ├── RoleTest.kt                   # [NEW] Role model tests
│   └── UserRoleTest.kt               # [NEW] User-role mapping tests
├── repositories/
│   ├── UserRepositoryTest.kt         # [EXISTING] User repository tests
│   └── RoleRepositoryTest.kt         # [NEW] Role repository tests
├── services/
│   ├── UserServiceTest.kt            # [EXISTING] User service tests
│   └── AuthorizationServiceTest.kt   # [NEW] Authorization service tests
├── routes/
│   ├── UserRoutesTest.kt             # [EXISTING] User route tests
│   ├── RoleRoutesTest.kt             # [NEW] Role route tests
│   └── DemoRoutesTest.kt             # [NEW] Demo route tests
├── e2e/
│   ├── UserE2ETest.kt                # [EXISTING] User E2E tests
│   └── AuthorizationE2ETest.kt       # [NEW] Authorization E2E tests
└── di/
    └── AppModuleTest.kt              # [EXISTING] DI configuration tests
```

## Key Implementation Details

### Database Schema

**RoleTable**
- `name` (VARCHAR, PRIMARY KEY): Unique role identifier
- `description` (VARCHAR, NULLABLE): Role description
- `createdAt` (TIMESTAMP): Creation timestamp

**UserRoleTable**
- `id` (INT, PRIMARY KEY, AUTO_INCREMENT): Unique identifier
- `userCode` (VARCHAR, FOREIGN KEY → UserTable): User identifier
- `roleName` (VARCHAR, FOREIGN KEY → RoleTable): Role name
- `assignedAt` (TIMESTAMP): Assignment timestamp
- UNIQUE CONSTRAINT on (userCode, roleName)

### Authentication Configuration

```kotlin
// Ktor authentication plugin configuration
install(Authentication) {
    bearer("auth-header") {
        authenticate { credential ->
            val userCode = credential.token
            if (userCode.isBlank()) null
            else UserPrincipal(userCode)
        }
    }
}
```

### Authorization Helper

```kotlin
// Route-level authorization
fun Route.requireRoles(vararg roles: String, build: Route.() -> Unit) {
    authenticate("auth-header") {
        intercept(ApplicationCallPipeline.Call) {
            val principal = call.principal<UserPrincipal>()
            val userRoles = authService.getUserRoles(principal.userCode)
            if (!userRoles.any { it in roles }) {
                throw ForbiddenException("Insufficient permissions")
            }
        }
        build()
    }
}
```

### Endpoint Examples

**Public Endpoint** (no authentication required)
```
GET /api/public/info
```

**Protected Endpoint** (requires specific role)
```
GET /api/admin/dashboard (requires "admin" role)
GET /api/moderator/actions (requires "moderator" role)
GET /api/user/profile (requires "user" role)
```

**Role Management** (admin only)
```
GET /api/users/{userCode}/roles
POST /api/users/{userCode}/roles
DELETE /api/users/{userCode}/roles/{roleName}
```

## Testing Strategy

### Unit Tests
- Model validation and business logic
- Repository CRUD operations
- Service authorization logic
- Role assignment/removal

### Integration Tests
- Route authentication and authorization
- Database transactions
- Error handling (401 vs 403)

### E2E Tests
- Complete authorization flows
- Multi-role scenarios
- Public vs protected endpoint differentiation
- Concurrent access patterns

## Complexity Tracking

Nessuna violazione della costituzione rilevata. L'implementazione segue i principi di semplicità:
- Usa feature esistenti di Ktor (authentication plugin)
- Schema database semplice (2 nuove tabelle)
- Pattern già stabiliti nel progetto (repository, service, routes)
- No caching o session management (stateless)

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| N/A | N/A | N/A |

## Dependencies

**Build.gradle.kts Updates**: None required - all necessary Ktor plugins already included:
- `ktor-server-auth` (included in ktor-server-core)
- Authentication and authorization features built into Ktor

**Existing Dependencies Used**:
- Ktor Server Core 2.3.7 (authentication support)
- Exposed ORM 0.46.0 (database tables)
- Koin 3.5.3 (dependency injection)
- Kotest 5.8.0 (testing)
- H2 Database 2.2.224 (storage)

## Success Metrics

- All 28 functional requirements (FR-001 to FR-028) implemented and tested
- 10 success criteria (SC-001 to SC-010) validated
- Test coverage > 80% for new code
- All existing tests continue to pass
- Role lookup performance < 50ms
- Authorization audit logging in place
- Clear differentiation between 401 and 403 errors
