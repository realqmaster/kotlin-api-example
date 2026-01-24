# Implementation Tasks: RBAC Authorization

**Feature**: 003-rbac-authorization  
**Created**: 2026-01-23  
**Plan**: [plan.md](./plan.md)

## Task Execution Plan

This document defines the complete task breakdown for implementing RBAC authorization. Tasks are organized into phases with clear dependencies and execution order.

### Execution Rules
- **Sequential Tasks**: Must complete in order within each phase
- **Parallel Tasks [P]**: Can execute concurrently (marked with [P])
- **Dependencies**: Later phases depend on earlier phases
- **TDD Approach**: Test tasks precede implementation tasks where applicable
- **Validation**: Each phase must be validated before proceeding

---

## Phase 0: Setup and Configuration

**Goal**: Prepare project infrastructure for RBAC implementation

### Task 0.1: Create Database Tables and Models
**ID**: RBAC-0.1  
**Type**: Implementation  
**Priority**: Critical  
**Status**: ✅ COMPLETED
**Files**: 
- `src/main/kotlin/com/example/db/RoleTable.kt` [CREATE]
- `src/main/kotlin/com/example/db/UserRoleTable.kt` [CREATE]
- `src/main/kotlin/com/example/db/DatabaseConfig.kt` [MODIFY]
- `src/main/kotlin/com/example/models/Role.kt` [CREATE]
- `src/main/kotlin/com/example/models/UserRole.kt` [CREATE]

**Description**: Create Exposed table definitions for Roles and UserRoles. Update DatabaseConfig to include new tables in schema creation. Create data classes for Role and UserRole entities.

**Acceptance Criteria**:
- [X] RoleTable with name (PK), description, createdAt columns
- [X] UserRoleTable with id (PK), userCode (FK), roleName (FK), assignedAt, unique constraint
- [X] DatabaseConfig creates all tables on init
- [X] Role and UserRole data classes created

**Dependencies**: None

---

### Task 0.2: Create Exception Classes
**ID**: RBAC-0.2  
**Type**: Implementation  
**Priority**: Critical  
**Status**: ✅ COMPLETED
**Files**: 
- `src/main/kotlin/com/example/exceptions/Exceptions.kt` [MODIFY]

**Description**: Add authentication and authorization exception classes (UnauthorizedException, ForbiddenException) to support proper error handling.

**Acceptance Criteria**:
- [X] UnauthorizedException class created
- [X] ForbiddenException class created
- [X] Exceptions include meaningful error messages

**Dependencies**: None

---

### Task 0.3 [P]: Create DTOs
**ID**: RBAC-0.3  
**Type**: Implementation  
**Priority**: High  
**Status**: ✅ COMPLETED
**Files**: 
- `src/main/kotlin/com/example/dto/RoleDto.kt` [CREATE]
- `src/main/kotlin/com/example/dto/UserRoleDto.kt` [CREATE]

**Description**: Create data transfer objects for Role and UserRole entities with serialization support.

**Acceptance Criteria**:
- [X] RoleDto with name and description fields
- [X] UserRoleDto with userCode, roleName, assignedAt fields
- [X] @Serializable annotations applied

**Dependencies**: None (can run in parallel with 0.1 and 0.2)

---

## Phase 1: Repository Layer

**Goal**: Implement data access layer for roles and user-role mappings

### Task 1.1: Create Role Repository Interface and Implementation
**ID**: RBAC-1.1  
**Type**: Implementation  
**Priority**: Critical  
**Status**: ✅ COMPLETED
**Files**: 
- `src/main/kotlin/com/example/repositories/RoleRepository.kt` [CREATE]
- `src/main/kotlin/com/example/repositories/RoleRepositoryImpl.kt` [CREATE]

**Description**: Create repository interface and implementation for role CRUD operations and user-role mappings.

**Acceptance Criteria**:
- [X] getAllRoles() returns all available roles
- [X] getRolesByUserCode(userCode) returns roles for specific user
- [X] assignRoleToUser(userCode, roleName) creates user-role mapping
- [X] removeRoleFromUser(userCode, roleName) removes mapping
- [X] Duplicate assignments prevented (idempotent)
- [X] Case-insensitive role name comparison

**Dependencies**: Task 0.1 (database tables)

---

### Task 1.2: Write Repository Unit Tests
**ID**: RBAC-1.2  
**Type**: Testing  
**Priority**: High  
**Status**: ✅ COMPLETED
**Files**: 
- `src/test/kotlin/com/example/repositories/RoleRepositoryTest.kt` [CREATE]

**Description**: Create comprehensive unit tests for RoleRepository covering all CRUD operations, edge cases, and error conditions.

**Acceptance Criteria**:
- [X] Test role assignment and retrieval
- [X] Test duplicate assignment prevention
- [X] Test role removal
- [X] Test case-insensitive role lookup
- [X] Test non-existent user handling
- [X] Test empty role list for user with no roles

**Dependencies**: Task 1.1

---

## Phase 2: Service Layer

**Goal**: Implement business logic for authorization decisions

### Task 2.1: Create Authorization Service
**ID**: RBAC-2.1  
**Type**: Implementation  
**Priority**: Critical  
**Status**: ✅ COMPLETED
**Files**:
- `src/main/kotlin/com/example/services/AuthorizationService.kt` [CREATE]
- `src/main/kotlin/com/example/services/AuthorizationServiceImpl.kt` [CREATE]

**Description**: Create service interface and implementation for authorization logic including role validation and permission checking.

**Acceptance Criteria**:
- [X] getUserRoles(userCode) retrieves user's roles
- [X] hasAnyRole(userCode, requiredRoles) checks if user has any of required roles
- [X] hasAllRoles(userCode, requiredRoles) checks if user has all required roles
- [X] Audit logging for authorization decisions
- [X] Fail-secure on database errors

**Dependencies**: Task 1.1 (repository layer)

---

### Task 2.2: Write Service Unit Tests
**ID**: RBAC-2.2  
**Type**: Testing  
**Priority**: High  
**Status**: ✅ COMPLETED
**Files**:
- `src/test/kotlin/com/example/services/AuthorizationServiceTest.kt` [CREATE]

**Description**: Create unit tests for AuthorizationService covering authorization logic and edge cases.

**Acceptance Criteria**:
- [X] Test hasAnyRole with single and multiple roles
- [X] Test user with no roles
- [X] Test non-existent user
- [X] Test authorization decisions logged
- [X] Test database error handling

**Dependencies**: Task 2.1

---

### Task 2.3: Update Dependency Injection Module
**ID**: RBAC-2.3  
**Type**: Implementation  
**Priority**: Critical  
**Status**: ✅ COMPLETED
**Files**:
- `src/main/kotlin/com/example/di/AppModule.kt` [MODIFY]

**Description**: Register new repositories and services in Koin module.

**Acceptance Criteria**:
- [X] RoleRepository registered as singleton
- [X] AuthorizationService registered as singleton
- [X] Dependencies properly wired

**Dependencies**: Tasks 1.1 and 2.1

---

## Phase 3: Authentication and Authorization Plugins

**Goal**: Configure Ktor authentication and create authorization middleware

### Task 3.1: Create Authentication Plugin
**ID**: RBAC-3.1  
**Type**: Implementation  
**Priority**: Critical  
**Status**: ✅ COMPLETED
**Files**:
- `src/main/kotlin/com/example/plugins/Authentication.kt` [CREATE]
- `src/main/kotlin/com/example/Application.kt` [MODIFY]

**Description**: Configure Ktor authentication to validate X-User-Code header and create UserPrincipal.

**Acceptance Criteria**:
- [X] Custom authentication scheme for X-User-Code header
- [X] Extracts user code from header
- [X] Validates header is not empty or whitespace
- [X] Creates UserPrincipal with user code
- [X] Returns null for missing/invalid headers
- [X] Plugin installed in Application.module()

**Dependencies**: Task 0.2 (exceptions)

---

### Task 3.2: Create Authorization Plugin and Helpers
**ID**: RBAC-3.2  
**Type**: Implementation  
**Priority**: Critical  
**Status**: ✅ COMPLETED
**Files**:
- `src/main/kotlin/com/example/plugins/Authorization.kt` [CREATE]

**Description**: Create authorization middleware and route extension functions for role-based access control.

**Acceptance Criteria**:
- [X] requireRoles() extension function for Route
- [X] Validates user has at least one required role (OR logic)
- [X] Throws ForbiddenException for insufficient permissions
- [X] Throws UnauthorizedException for missing authentication
- [X] Integrates with AuthorizationService
- [X] Audit logging for access decisions

**Dependencies**: Tasks 2.1 and 3.1

---

### Task 3.3: Update Error Handling for Auth Exceptions
**ID**: RBAC-3.3  
**Type**: Implementation  
**Priority**: High  
**Status**: ✅ COMPLETED
**Files**:
- `src/main/kotlin/com/example/plugins/ErrorHandling.kt` [MODIFY]

**Description**: Update status pages to handle UnauthorizedException (401) and ForbiddenException (403) with appropriate responses.

**Acceptance Criteria**:
- [X] UnauthorizedException returns 401 Unauthorized
- [X] ForbiddenException returns 403 Forbidden
- [X] Error messages don't expose sensitive security details
- [X] Consistent error response format

**Dependencies**: Tasks 0.2 and 3.1

---

## Phase 4: Route Implementation

**Goal**: Create role management and demonstration endpoints

### Task 4.1: Create Role Management Routes
**ID**: RBAC-4.1  
**Type**: Implementation  
**Priority**: High  
**Status**: ✅ COMPLETED
**Files**:
- `src/main/kotlin/com/example/routes/RoleRoutes.kt` [CREATE]
- `src/main/kotlin/com/example/plugins/Routing.kt` [MODIFY]

**Description**: Implement admin-only endpoints for viewing and managing user role assignments.

**Acceptance Criteria**:
- [X] GET /api/users/{userCode}/roles - view user's roles (admin only)
- [X] POST /api/users/{userCode}/roles - assign role (admin only)
- [X] DELETE /api/users/{userCode}/roles/{roleName} - remove role (admin only)
- [X] Endpoints require "admin" role
- [X] Input validation for userCode and roleName
- [X] Returns appropriate DTOs

**Dependencies**: Tasks 2.1 and 3.2

---

### Task 4.2: Create Demonstration Routes
**ID**: RBAC-4.2  
**Type**: Implementation  
**Priority**: High  
**Status**: ✅ COMPLETED
**Files**:
- `src/main/kotlin/com/example/routes/DemoRoutes.kt` [CREATE]
- `src/main/kotlin/com/example/plugins/Routing.kt` [MODIFY]

**Description**: Create demonstration endpoints for different role levels and public access.

**Acceptance Criteria**:
- [X] GET /api/public/info - public endpoint (no auth required)
- [X] GET /api/demo/admin - admin-only endpoint
- [X] GET /api/demo/moderator - moderator-only endpoint
- [X] GET /api/demo/user - user-only endpoint
- [X] Each endpoint returns role-specific information
- [X] Proper role requirements enforced

**Dependencies**: Task 3.2

---

### Task 4.3 [P]: Write Route Unit Tests
**ID**: RBAC-4.3  
**Type**: Testing  
**Priority**: High  
**Files**: 
- `src/test/kotlin/com/example/routes/RoleRoutesTest.kt` [CREATE]
- `src/test/kotlin/com/example/routes/DemoRoutesTest.kt` [CREATE]

**Description**: Create unit tests for role management and demonstration routes.

**Acceptance Criteria**:
- [X] Test role assignment/removal endpoints
- [X] Test admin-only access enforcement
- [X] Test demonstration endpoints for each role
- [X] Test public endpoint access without auth
- [X] Test 401 responses for missing auth
- [X] Test 403 responses for insufficient permissions

**Dependencies**: Tasks 4.1 and 4.2

---

## Phase 5: Database Initialization and Seeding

**Goal**: Populate database with sample data for demonstration

### Task 5.1: Create Database Seed Data
**ID**: RBAC-5.1  
**Type**: Implementation  
**Priority**: Medium  
**Status**: ✅ COMPLETED
**Files**: 
- `src/main/kotlin/com/example/db/DatabaseConfig.kt` [MODIFY]

**Description**: Add seed data initialization to populate roles and user-role assignments for testing.

**Acceptance Criteria**:
- [X] Seed standard roles (admin, moderator, user)
- [X] Assign sample roles to existing test users
- [X] Create at least one user per role for testing
- [X] Idempotent seeding (safe to run multiple times)
- [X] Logging of seeding operations

**Dependencies**: Task 1.1

---

## Phase 6: End-to-End Testing

**Goal**: Validate complete authorization flows

### Task 6.1: Create E2E Authorization Tests
**ID**: RBAC-6.1  
**Type**: Testing  
**Priority**: Critical  
**Files**: 
- `src/test/kotlin/com/example/e2e/AuthorizationE2ETest.kt` [CREATE]

**Description**: Create comprehensive end-to-end tests covering all user stories and acceptance scenarios from spec.

**Acceptance Criteria**:
- [X] Test User Story 1 scenarios (role-based access control)
- [X] Test User Story 2 scenarios (trusted header authentication)
- [X] Test User Story 3 scenarios (role management)
- [X] Test User Story 4 scenarios (public vs protected endpoints)
- [X] Test all edge cases from spec
- [X] Test concurrent access patterns
- [X] All tests pass

**Dependencies**: Tasks 4.1, 4.2, and 5.1

---

## Phase 7: Model Tests

**Goal**: Ensure data models are properly validated

### Task 7.1 [P]: Write Model Unit Tests
**ID**: RBAC-7.1  
**Type**: Testing  
**Priority**: Medium  
**Files**: 
- `src/test/kotlin/com/example/models/RoleTest.kt` [CREATE]
- `src/test/kotlin/com/example/models/UserRoleTest.kt` [CREATE]

**Description**: Create unit tests for Role and UserRole model validation and business logic.

**Acceptance Criteria**:
- [X] Test Role model creation and validation
- [X] Test UserRole model creation and validation
- [X] Test timestamp handling
- [X] Test data class equality and hashing

**Dependencies**: Task 0.1 (can run in parallel with other testing tasks)

---

## Phase 8: Documentation and Polish

**Goal**: Complete documentation and validate all requirements

### Task 8.1: Update OpenAPI Documentation
**ID**: RBAC-8.1  
**Type**: Documentation  
**Priority**: Medium  
**Files**: 
- `src/main/resources/openapi/documentation.yaml` [MODIFY]

**Description**: Update OpenAPI specification to document new endpoints, authentication scheme, and error responses.

**Acceptance Criteria**:
- [X] X-User-Code header documented as security scheme
- [X] All new endpoints documented with examples
- [X] 401 and 403 responses documented
- [X] Role requirements documented per endpoint

**Dependencies**: Tasks 4.1 and 4.2

---

### Task 8.2: Update Project Documentation
**ID**: RBAC-8.2  
**Type**: Documentation  
**Priority**: Low  
**Files**: 
- `README.md` [MODIFY]
- `API_EXAMPLES.md` [MODIFY]

**Description**: Update project README and API examples to include RBAC usage and testing instructions.

**Acceptance Criteria**:
- [X] README updated with RBAC feature description
- [X] API_EXAMPLES updated with role-based access examples
- [X] Testing instructions for different roles
- [X] Header authentication explained

**Dependencies**: Task 8.1

---

### Task 8.3: Run Full Test Suite and Validation
**ID**: RBAC-8.3  
**Type**: Validation  
**Priority**: Critical  
**Files**: N/A

**Description**: Execute complete test suite, validate code coverage, ensure all existing tests still pass.

**Acceptance Criteria**:
- [X] All unit tests pass
- [X] All integration tests pass
- [X] All E2E tests pass
- [X] Code coverage > 80% for new code
- [X] All existing user CRUD tests still pass
- [X] No breaking changes to existing API

**Dependencies**: All previous tasks

---

## Task Summary

**Total Tasks**: 20  
**Critical**: 11  
**High**: 6  
**Medium**: 2  
**Low**: 1

**Parallel Tasks**: 3 (marked with [P])

## Validation Checklist

Upon completion, verify:
- [ ] All 28 functional requirements (FR-001 to FR-028) implemented
- [ ] All 10 success criteria (SC-001 to SC-010) validated
- [ ] All user story acceptance scenarios passing
- [ ] Edge cases handled appropriately
- [ ] Authorization audit logging operational
- [ ] Performance < 50ms for role lookups
- [ ] All existing tests continue to pass
- [ ] Documentation updated and accurate
