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
