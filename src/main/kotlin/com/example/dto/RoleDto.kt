package com.example.dto

import kotlinx.serialization.Serializable

/**
 * Response DTO for role data.
 */
@Serializable
data class RoleResponse(
    val name: String,
    val description: String?,
    val createdAt: String // ISO 8601 format
)

/**
 * Request DTO for assigning a role to a user.
 */
@Serializable
data class AssignRoleRequest(
    val roleName: String
)

/**
 * Response DTO for user-role assignment.
 */
@Serializable
data class UserRoleResponse(
    val userCode: String,
    val roleName: String,
    val assignedAt: String // ISO 8601 format
)

/**
 * Response DTO for a list of roles.
 */
@Serializable
data class UserRolesResponse(
    val userCode: String,
    val roles: List<String>
)
