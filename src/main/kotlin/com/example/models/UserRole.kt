package com.example.models

import java.time.Instant

/**
 * User-Role mapping entity.
 * Represents the many-to-many relationship between users and roles.
 */
data class UserRole(
    val id: Int? = null,
    val userCode: String,
    val roleName: String,
    val assignedAt: Instant = Instant.now()
)
