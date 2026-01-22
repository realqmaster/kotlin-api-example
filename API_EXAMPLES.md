# User CRUD API - Manual Testing Guide

This file contains example HTTP requests for testing the User CRUD API manually.
You can use these with tools like curl, Postman, or IntelliJ HTTP Client.

## Base URL
```
http://localhost:8080
```

## 1. Create User

### Request
```http
POST http://localhost:8080/users
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Doe",
  "dayOfBirth": "1990-01-15"
}
```

### Expected Response: 201 Created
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

---

## 2. Get User by ID

### Request
```http
GET http://localhost:8080/users/1
```

### Expected Response: 200 OK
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

---

## 3. Get All Users

### Request
```http
GET http://localhost:8080/users
```

### Expected Response: 200 OK
```json
[
  {
    "id": 1,
    "firstName": "John",
    "lastName": "Doe",
    "dayOfBirth": "1990-01-15",
    "createdAt": "2026-01-22T10:30:00Z",
    "updatedAt": "2026-01-22T10:30:00Z"
  }
]
```

---

## 4. Search Users by First Name

### Request
```http
GET http://localhost:8080/users?firstName=John
```

### Expected Response: 200 OK
```json
[
  {
    "id": 1,
    "firstName": "John",
    "lastName": "Doe",
    "dayOfBirth": "1990-01-15",
    "createdAt": "2026-01-22T10:30:00Z",
    "updatedAt": "2026-01-22T10:30:00Z"
  }
]
```

---

## 5. Search Users by Last Name

### Request
```http
GET http://localhost:8080/users?lastName=Doe
```

---

## 6. Combined Search

### Request
```http
GET http://localhost:8080/users?firstName=John&lastName=Doe
```

---

## 7. Update User

### Request
```http
PUT http://localhost:8080/users/1
Content-Type: application/json

{
  "firstName": "Jane",
  "lastName": "Smith",
  "dayOfBirth": "1990-01-15"
}
```

### Expected Response: 200 OK
```json
{
  "id": 1,
  "firstName": "Jane",
  "lastName": "Smith",
  "dayOfBirth": "1990-01-15",
  "createdAt": "2026-01-22T10:30:00Z",
  "updatedAt": "2026-01-22T11:00:00Z"
}
```

---

## 8. Delete User

### Request
```http
DELETE http://localhost:8080/users/1
```

### Expected Response: 204 No Content

---

## Error Cases

### Invalid User (404)
```http
GET http://localhost:8080/users/999
```

**Response: 404 Not Found**
```json
{
  "error": "UserNotFound",
  "message": "User not found with id: 999",
  "timestamp": "2026-01-22T10:30:00Z"
}
```

---

### Validation Error (400)
```http
POST http://localhost:8080/users
Content-Type: application/json

{
  "firstName": "",
  "lastName": "Doe",
  "dayOfBirth": "1990-01-15"
}
```

**Response: 400 Bad Request**
```json
{
  "error": "ValidationError",
  "message": "First name is required and cannot be blank",
  "timestamp": "2026-01-22T10:30:00Z"
}
```

---

### Future Date of Birth (400)
```http
POST http://localhost:8080/users
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Doe",
  "dayOfBirth": "2030-01-15"
}
```

**Response: 400 Bad Request**
```json
{
  "error": "ValidationError",
  "message": "Date of birth must be in the past",
  "timestamp": "2026-01-22T10:30:00Z"
}
```

---

## Using curl

```bash
# Create User
curl -X POST http://localhost:8080/users \
  -H "Content-Type: application/json" \
  -d '{"firstName":"John","lastName":"Doe","dayOfBirth":"1990-01-15"}'

# Get User
curl http://localhost:8080/users/1

# Get All Users
curl http://localhost:8080/users

# Search Users
curl "http://localhost:8080/users?firstName=John"

# Update User
curl -X PUT http://localhost:8080/users/1 \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Jane","lastName":"Smith","dayOfBirth":"1990-01-15"}'

# Delete User
curl -X DELETE http://localhost:8080/users/1
```

---

## Documentation

Visit the Swagger UI for interactive API documentation:
```
http://localhost:8080/swagger
```

OpenAPI specification:
```
http://localhost:8080/openapi
```
