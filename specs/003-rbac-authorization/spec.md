# Feature Specification: RBAC Authorization with Trusted Header Authentication

**Feature Branch**: `003-rbac-authorization`  
**Created**: 2026-01-23  
**Status**: Draft  
**Input**: User description: "Add RBAC authorization with trusted X-User-Code header authentication and role extraction from in-memory database"

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Role-Based Access Control for Protected Resources (Priority: P1)

An authenticated user attempts to access a protected API endpoint. The system validates their X-User-Code header, retrieves their assigned roles from the database, and either grants or denies access based on whether they have the required role for that endpoint.

**Why this priority**: This is the core RBAC functionality - without role-based access control, the feature provides no value. This is the foundation that all other authorization features build upon.

**Independent Test**: Can be fully tested by creating test users with different roles in the database, making API requests with their X-User-Code headers, and verifying that access is granted or denied based on role requirements. Delivers immediate security value by controlling who can access specific resources.

**Acceptance Scenarios**:

1. **Given** a user with "admin" role exists in the database, **When** they access an admin-only endpoint with valid X-User-Code header, **Then** the request succeeds with 200 OK
2. **Given** a user with "user" role exists in the database, **When** they access an admin-only endpoint with valid X-User-Code header, **Then** the request fails with 403 Forbidden
3. **Given** a user with multiple roles ("user" and "moderator"), **When** they access a moderator-only endpoint with valid X-User-Code header, **Then** the request succeeds with 200 OK
4. **Given** an authenticated user, **When** they access a public endpoint without role requirements, **Then** the request succeeds with 200 OK

---

### User Story 2 - Trusted Header Authentication (Priority: P2)

An externally authenticated user accesses the API with their identity provided via the X-User-Code header. The system trusts this header as the authoritative source of user identity and uses it to identify the user for role extraction.

**Why this priority**: Authentication is a prerequisite for authorization, but since it's delegated to an external system, this story focuses on properly trusting and validating the header format rather than implementing authentication logic.

**Independent Test**: Can be tested by making API requests with various X-User-Code header values and verifying that the system correctly extracts the user identity. Delivers value by establishing the authentication trust boundary.

**Acceptance Scenarios**:

1. **Given** a valid X-User-Code header is provided, **When** the request reaches the API, **Then** the system extracts the user code and uses it for role lookup
2. **Given** no X-User-Code header is provided, **When** the request reaches a protected endpoint, **Then** the request fails with 401 Unauthorized
3. **Given** an empty X-User-Code header is provided, **When** the request reaches a protected endpoint, **Then** the request fails with 401 Unauthorized
4. **Given** a user code that doesn't exist in the database, **When** they access a protected endpoint, **Then** the request fails with 403 Forbidden (user authenticated but has no roles)

---

### User Story 3 - Role Management and Demonstration (Priority: P3)

API administrators can view and manage user role assignments through dedicated endpoints. This allows testing and demonstrating the RBAC functionality by assigning roles to users and immediately seeing the authorization effects.

**Why this priority**: While important for demonstrating the feature and managing roles, the core authorization logic (P1) can function without dedicated management endpoints using database-seeded test data.

**Independent Test**: Can be tested by calling role management endpoints to assign/remove roles and verifying that subsequent authorization decisions reflect these changes. Delivers value by providing operational visibility and control over authorization.

**Acceptance Scenarios**:

1. **Given** an admin user, **When** they call GET /api/users/{userCode}/roles, **Then** they receive a list of roles assigned to that user
2. **Given** an admin user, **When** they call POST /api/users/{userCode}/roles with a new role, **Then** the role is assigned and subsequent requests with that user code have the new permissions
3. **Given** an admin user, **When** they call DELETE /api/users/{userCode}/roles/{role}, **Then** the role is removed and subsequent requests with that user code lose those permissions
4. **Given** a non-admin user, **When** they attempt to access role management endpoints, **Then** the request fails with 403 Forbidden

---

### User Story 4 - Public vs Protected Endpoint Differentiation (Priority: P4)

Some API endpoints are public and accessible without any role requirements, while others require specific roles. The system clearly distinguishes between public and protected endpoints, allowing unrestricted access to public resources while enforcing role requirements on protected ones.

**Why this priority**: This provides flexibility in API design but isn't critical for the core RBAC demonstration. P1 can be demonstrated with all endpoints being protected.

**Independent Test**: Can be tested by accessing various endpoints with and without authentication and verifying that public endpoints work without X-User-Code header while protected endpoints enforce role requirements.

**Acceptance Scenarios**:

1. **Given** a public endpoint exists, **When** a request is made without X-User-Code header, **Then** the request succeeds with 200 OK
2. **Given** a protected endpoint exists, **When** a request is made without X-User-Code header, **Then** the request fails with 401 Unauthorized
3. **Given** an authenticated user with no roles, **When** they access a public endpoint, **Then** the request succeeds with 200 OK
4. **Given** an authenticated user with no roles, **When** they access a protected endpoint requiring a role, **Then** the request fails with 403 Forbidden

---

### Edge Cases

- What happens when a user has multiple roles and only one is required for access? (Should grant access)
- What happens when an endpoint requires multiple roles and the user only has some of them? (Should deny access unless the requirement is OR-based)
- What happens when the X-User-Code header contains special characters or very long values? (Should validate and reject invalid formats)
- What happens when the database connection fails during role lookup? (Should fail securely and deny access)
- How does the system handle concurrent role changes while a user has active requests? (Should use the roles at the time of the request)
- What happens when an endpoint has no role requirements specified? (Should be treated as public or deny by default - needs architectural decision)
- How does the system handle case sensitivity in role names? (Should be case-insensitive or case-sensitive - needs standardization)
- What happens when the same role is assigned to a user multiple times? (Should be idempotent and store unique roles only)

## Requirements *(mandatory)*

### Functional Requirements

#### Authentication Requirements

- **FR-001**: System MUST accept the X-User-Code header from authenticated clients as the trusted source of user identity
- **FR-002**: System MUST reject requests to protected endpoints that do not include the X-User-Code header with 401 Unauthorized status
- **FR-003**: System MUST reject requests with empty or whitespace-only X-User-Code header values with 401 Unauthorized status
- **FR-004**: System MUST validate X-User-Code header format and reject invalid formats with 400 Bad Request status

#### Role Management Requirements

- **FR-005**: System MUST store user-to-role mappings in the in-memory database
- **FR-006**: System MUST support multiple role assignments per user
- **FR-007**: System MUST retrieve all roles assigned to a user based on their X-User-Code value
- **FR-008**: System MUST handle users with no assigned roles (new or deactivated users)
- **FR-009**: System MUST ensure role names are stored and compared consistently (case-sensitive or case-insensitive approach must be applied uniformly)

#### Authorization Requirements

- **FR-010**: System MUST evaluate role requirements for protected endpoints before allowing access
- **FR-011**: System MUST grant access when a user possesses at least one of the required roles for an endpoint
- **FR-012**: System MUST deny access with 403 Forbidden status when an authenticated user lacks the required roles
- **FR-013**: System MUST deny access with 403 Forbidden status when the X-User-Code does not correspond to any user in the database
- **FR-014**: System MUST allow unrestricted access to public endpoints regardless of authentication or role status
- **FR-015**: System MUST distinguish between authentication failure (401) and authorization failure (403) in error responses

#### Demonstration Requirements

- **FR-016**: System MUST provide at least one protected endpoint that requires the "admin" role for demonstration purposes
- **FR-017**: System MUST provide at least one protected endpoint that requires the "user" role for demonstration purposes
- **FR-018**: System MUST provide at least one protected endpoint that requires the "moderator" role for demonstration purposes
- **FR-019**: System MUST provide endpoints for viewing user role assignments (accessible to admin role only)
- **FR-020**: System MUST provide endpoints for assigning roles to users (accessible to admin role only)
- **FR-021**: System MUST provide endpoints for removing roles from users (accessible to admin role only)

#### Error Handling and Security Requirements

- **FR-022**: System MUST fail securely by denying access when role lookup fails due to database errors
- **FR-023**: System MUST log all authorization decisions (granted/denied) for security auditing
- **FR-024**: System MUST not expose sensitive information about role requirements or user roles in error responses to unauthorized users
- **FR-025**: System MUST return clear error messages that distinguish between "not authenticated" and "not authorized"

#### Data Integrity Requirements

- **FR-026**: System MUST prevent duplicate role assignments for the same user-role combination
- **FR-027**: System MUST validate that role names are non-empty when assigning roles
- **FR-028**: System MUST validate that user codes are non-empty when assigning roles

### Key Entities

- **User**: Represents an externally authenticated individual identified by a unique user code (from X-User-Code header). Users exist in the database with their assigned roles. Attributes include: user code (unique identifier), assigned roles (collection), created/updated timestamps.

- **Role**: Represents a named permission group that can be assigned to users. Examples include "admin", "user", "moderator". Attributes include: role name (unique identifier), description (optional).

- **UserRole**: Represents the many-to-many relationship between Users and Roles. Each UserRole links one user to one role, allowing users to have multiple roles. Attributes include: user code, role name, assigned timestamp.

- **Protected Endpoint**: Represents an API endpoint that requires specific role(s) for access. Not necessarily stored in database, but defined in code/configuration. Attributes include: endpoint path, HTTP method, required roles (collection), public/protected flag.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Unauthorized users attempting to access admin-only endpoints receive 403 Forbidden response 100% of the time
- **SC-002**: Users with appropriate roles can successfully access protected endpoints within 200ms of request submission
- **SC-003**: Role assignments and removals take effect immediately on the next request (no caching delays beyond 1 second)
- **SC-004**: System correctly differentiates between authentication failures (missing X-User-Code) and authorization failures (insufficient roles) with appropriate HTTP status codes
- **SC-005**: At least 3 demonstration endpoints exist (admin-only, user-only, moderator-only) that clearly show RBAC functionality in action
- **SC-006**: Administrators can view, assign, and remove user roles through dedicated API endpoints with changes reflected in real-time
- **SC-007**: Public endpoints remain accessible without authentication while protected endpoints enforce role requirements 100% of the time
- **SC-008**: All authorization decisions (granted/denied) are logged with timestamp, user code, endpoint, and decision outcome
- **SC-009**: System handles 100 concurrent requests with role-based authorization without degradation in response time
- **SC-010**: Zero security incidents where users access resources beyond their assigned role permissions during testing and demonstration

## Assumptions

1. **External Authentication Trust**: The X-User-Code header is assumed to be set by a trusted external authentication system (e.g., API Gateway, authentication proxy). The application will not validate the authenticity of this header beyond format validation.

2. **Role Naming Convention**: Role names will follow a simple alphanumeric naming convention (e.g., "admin", "user", "moderator") and will be case-insensitive for comparison purposes to avoid confusion.

3. **Database Initialization**: The in-memory database will be seeded with sample users and roles on application startup for demonstration purposes.

4. **OR-based Role Requirements**: When an endpoint requires multiple roles, possessing ANY ONE of the required roles grants access (OR logic), not requiring ALL roles (AND logic).

5. **No Role Hierarchy**: Roles do not inherit permissions from other roles. Each role is independent (e.g., "admin" does not automatically include "user" permissions unless explicitly assigned both roles).

6. **Session-less Design**: Each request is evaluated independently based on the X-User-Code header and current database state. No session management or token caching is implemented.

7. **Performance Expectations**: Role lookups from the in-memory database are expected to complete in under 50ms for the vast majority of requests under normal load.

8. **Audit Logging Format**: Authorization audit logs will use structured logging format compatible with the existing application logging framework (logback).

9. **Error Message Detail**: Error responses will include enough information for debugging (in development) but avoid exposing sensitive security details in production environments.

10. **Default Deny**: Endpoints without explicit role requirements will be treated as public by default, but the framework will support easily marking endpoints as protected.
