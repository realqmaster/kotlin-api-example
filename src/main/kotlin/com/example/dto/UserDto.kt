package com.example.dto

import kotlinx.serialization.Serializable

/**
 * Request DTO for creating a new user.
 */
@Serializable
data class CreateUserRequest(
    val code: String,
    val firstName: String,
    val lastName: String,
    val dayOfBirth: String // ISO 8601 format: yyyy-MM-dd
)

/**
 * Request DTO for updating a user.
 */
@Serializable
data class UpdateUserRequest(
    val code: String,
    val firstName: String,
    val lastName: String,
    val dayOfBirth: String // ISO 8601 format: yyyy-MM-dd
)

/**
 * Response DTO for user data.
 */
@Serializable
data class UserResponse(
    val id: Long,
    val code: String,
    val firstName: String,
    val lastName: String,
    val dayOfBirth: String, // ISO 8601 format: yyyy-MM-dd
    val createdAt: String, // ISO 8601 format
    val updatedAt: String  // ISO 8601 format
)

/**
 * Error response DTO.
 */
@Serializable
data class ErrorResponse(
    val error: String,
    val message: String,
    val timestamp: String
)
