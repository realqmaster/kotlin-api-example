package com.example.models

import java.time.Instant
import java.time.LocalDate

/**
 * User entity representing a person in the system.
 *
 * @property id Unique identifier (null for new users)
 * @property code Unique user code for authentication (required)
 * @property firstName User's first name (required)
 * @property lastName User's last name (required)
 * @property dayOfBirth User's date of birth in ISO 8601 format (required)
 * @property createdAt Timestamp when the user was created (auto-generated)
 * @property updatedAt Timestamp when the user was last updated (auto-updated)
 */
data class User(
    val id: Long? = null,
    val code: String,
    val firstName: String,
    val lastName: String,
    val dayOfBirth: LocalDate,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
) {
    init {
        require(code.isNotBlank()) { "Code cannot be blank" }
        require(firstName.isNotBlank()) { "First name cannot be blank" }
        require(lastName.isNotBlank()) { "Last name cannot be blank" }
        require(!dayOfBirth.isAfter(LocalDate.now())) { "Date of birth cannot be in the future" }
    }
}
