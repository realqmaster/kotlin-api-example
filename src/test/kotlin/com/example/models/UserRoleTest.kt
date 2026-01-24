package com.example.models

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import java.time.Instant

/**
 * Unit tests for UserRole data class.
 */
class UserRoleTest : StringSpec({

    "UserRole should be created with all fields" {
        val userRole = UserRole(
            id = 1,
            userCode = "user123",
            roleName = "admin",
            assignedAt = Instant.now()
        )

        userRole.id shouldBe 1
        userRole.userCode shouldBe "user123"
        userRole.roleName shouldBe "admin"
        userRole.assignedAt shouldNotBe null
    }

    "UserRole should be created without id (for new assignments)" {
        val userRole = UserRole(
            userCode = "user456",
            roleName = "moderator"
        )

        userRole.id shouldBe null
        userRole.userCode shouldBe "user456"
        userRole.roleName shouldBe "moderator"
        userRole.assignedAt shouldNotBe null
    }

    "UserRole should have default assignedAt timestamp" {
        val userRole = UserRole(
            userCode = "user789",
            roleName = "user"
        )

        userRole.assignedAt shouldNotBe null
    }

    "UserRole should accept custom assignedAt timestamp" {
        val customTime = Instant.parse("2024-01-01T00:00:00Z")
        val userRole = UserRole(
            userCode = "user123",
            roleName = "admin",
            assignedAt = customTime
        )

        userRole.assignedAt shouldBe customTime
    }

    "UserRole should preserve case in userCode and roleName" {
        val userRole = UserRole(
            userCode = "USER123",
            roleName = "ADMIN"
        )

        userRole.userCode shouldBe "USER123"
        userRole.roleName shouldBe "ADMIN"
    }
})
