# Feature Specification: User CRUD API

**Feature Branch**: `002-user-crud-api`  
**Created**: 2026-01-22  
**Status**: Draft  
**Input**: User description: "create/update feature specification for Ktor REST CRUD API for logical entity User with fields firstName,lastName,dayOfBirth, plus technical fields; Kotlin best practices reference."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Register new user (Priority: P1)

An authorized client submits user details (firstName, lastName, dayOfBirth) to register a person record for downstream use.

**Why this priority**: No downstream flows work without initial creation; foundational for CRUD coverage.

**Independent Test**: Send a create request with valid payload and verify persisted data and returned identifiers without needing other stories.

**Acceptance Scenarios**:

1. **Given** an authorized client with valid firstName, lastName, and a dayOfBirth not in the future, **When** they submit a create request, **Then** the system persists the user and returns an identifier with createdAt/updatedAt timestamps.
2. **Given** a payload missing a required field, **When** the client submits it, **Then** the system rejects it with field-level validation details without creating a record.

---

### User Story 2 - Maintain user details (Priority: P2)

A client retrieves an existing user and updates their personal details to keep records current.

**Why this priority**: Accuracy of personal data is critical for any user-related processing.

**Independent Test**: Create a user, then exercise retrieve and update endpoints to confirm current state and freshness of timestamps.

**Acceptance Scenarios**:

1. **Given** an existing active user identifier, **When** the client requests the record, **Then** the system returns all user fields including technical metadata.
2. **Given** an existing active user, **When** the client updates lastName and dayOfBirth with valid values, **Then** the system stores the changes, refreshes updatedAt, and returns the new representation.

---

### User Story 3 - List and retire users (Priority: P3)

A client lists users for administration and retires entries no longer needed.

**Why this priority**: Operators need visibility and lifecycle control; completed CRUD requires listing and deletion.

**Independent Test**: Create multiple users, list with pagination/filters, delete one, and verify visibility rules.

**Acceptance Scenarios**:

1. **Given** multiple active users, **When** the client lists users with pagination parameters, **Then** the system returns the requested page, total counts, and excludes retired users by default.
2. **Given** an existing active user, **When** the client issues a delete request, **Then** the system marks the user as retired (soft-deleted) and subsequent reads/lists exclude it or indicate its retired status.

---

### Edge Cases

- dayOfBirth in the future or more than 120 years ago is rejected with a clear validation reason.
- Names containing leading/trailing spaces are trimmed before validation; empty-after-trim fails.
- Duplicate firstName/lastName combinations are allowed; uniqueness is by identifier only.
- Delete on an already retired user returns an idempotent response without reactivating it.
- Listing beyond the last page returns an empty result set with accurate pagination metadata.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The API MUST accept creation of a User with firstName, lastName, and dayOfBirth, assign system-managed identifier and timestamps, and return the full representation including technical fields.
- **FR-002**: The API MUST validate inputs: firstName/lastName required, trimmed length 1-100; dayOfBirth provided as a calendar date in ISO 8601, not in the future, and not older than 120 years; invalid requests return field-level errors without side effects.
- **FR-003**: The API MUST allow retrieval of a non-retired User by identifier, returning personal fields plus read-only technical fields (id, createdAt, updatedAt, deletedAt/null).
- **FR-004**: The API MUST allow updates to firstName, lastName, and dayOfBirth for non-retired Users, enforcing the same validations and refreshing updatedAt while leaving createdAt and identifier unchanged.
- **FR-005**: The API MUST support soft deletion of a User, setting deletedAt and excluding retired Users from default reads and lists; repeated delete attempts MUST be idempotent and return a consistent confirmation without reactivation.
- **FR-006**: The API MUST list Users with pagination (default page size 20, max 100) and optional filters for active-only vs. include-retired and name prefix; responses MUST include total count and paging metadata.
- **FR-007**: The API MUST provide a consistent error model containing machine-readable codes, human-readable messages, and field-level details for validation failures.
- **FR-008**: The system MUST record audit information for create, update, and delete operations, capturing timestamp and calling principal when available.

### Key Entities *(include if feature involves data)*

- **User**: Represents an individual with firstName, lastName, and dayOfBirth. System-managed attributes include id (immutable identifier), createdAt (creation timestamp), updatedAt (last modification timestamp), and deletedAt (timestamp of retirement; null when active). Active state is derived from deletedAt being null.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: 95% of valid user creation requests return a persisted user with identifier and timestamps within 2 seconds.
- **SC-002**: 95% of retrieval requests for existing active users return the correct record within 1 second.
- **SC-003**: 99% of invalid create/update requests return field-specific validation details that explain the rejection without creating or altering records.
- **SC-004**: 100% of soft-deleted users are excluded from default list and read operations; attempts to access them return a clear retired/not-found response.
- **SC-005**: Listing responses return accurate pagination metadata (total count, page number, page size) for datasets up to 10,000 users with response times under 2 seconds for 95% of requests.

## Assumptions

- API security (authentication/authorization) is handled elsewhere; all scenarios assume an authorized client identity is available when required.
- Technical fields are system-managed and cannot be set by clients; format defaults: identifiers as UUIDs, timestamps in ISO 8601 UTC.
- Soft delete is the default lifecycle strategy; hard delete is not exposed.
- Date parsing uses calendar dates without time-of-day; time zone normalization uses UTC.
- Pagination defaults (page size 20, max 100) and filters are provided via standard query parameters.
