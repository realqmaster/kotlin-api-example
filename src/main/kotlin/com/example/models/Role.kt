package com.example.models

import java.time.Instant

/**
 * Role entity representing a named permission group.
 * Roles can be assigned to users to control access to protected resources.
 */
data class Role(
    val name: String,
    val description: String? = null,
    val createdAt: Instant = Instant.now()
)
