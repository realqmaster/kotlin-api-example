package com.example.models

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import java.time.Instant

/**
 * Unit tests for Role data class.
 */
class RoleTest : StringSpec({

    "Role should be created with name and description" {
        val role = Role(
            name = "admin",
            description = "Administrator role"
        )

        role.name shouldBe "admin"
        role.description shouldBe "Administrator role"
        role.createdAt shouldNotBe null
    }

    "Role should be created with name only" {
        val role = Role(
            name = "user",
            description = null
        )

        role.name shouldBe "user"
        role.description shouldBe null
    }

    "Role should have default createdAt timestamp" {
        val role = Role(name = "moderator")

        role.createdAt shouldNotBe null
    }

    "Role should accept custom createdAt timestamp" {
        val customTime = Instant.parse("2024-01-01T00:00:00Z")
        val role = Role(
            name = "admin",
            description = "Admin",
            createdAt = customTime
        )

        role.createdAt shouldBe customTime
    }

    "Role names should be case-preserving" {
        val role = Role(name = "ADMIN")
        role.name shouldBe "ADMIN"
    }
})
