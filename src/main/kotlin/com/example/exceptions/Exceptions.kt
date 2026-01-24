package com.example.exceptions

/**
 * Exception thrown when a user is not found.
 */
class UserNotFoundException(id: Long) : Exception("User not found with id: $id")

/**
 * Exception thrown when validation fails.
 */
class ValidationException(message: String) : Exception(message)

/**
 * Exception thrown when a duplicate user is detected.
 */
class DuplicateUserException(message: String) : Exception(message)

/**
 * Exception thrown when authentication is missing or invalid.
 * HTTP 401 Unauthorized
 */
class UnauthorizedException(message: String = "Authentication required") : Exception(message)

/**
 * Exception thrown when authorization fails (user lacks required permissions).
 * HTTP 403 Forbidden
 */
class ForbiddenException(message: String = "Insufficient permissions") : Exception(message)

