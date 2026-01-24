package com.example.services

import com.example.repositories.RoleRepository
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk

/**
 * Unit tests for AuthorizationService.
 */
class AuthorizationServiceTest : DescribeSpec({

    val roleRepository = mockk<RoleRepository>()
    val service = AuthorizationServiceImpl(roleRepository)

    describe("getUserRoles") {
        it("should return user roles from repository") {
            // Given
            coEvery { roleRepository.getRolesByUserCode("user123") } returns listOf("admin", "user")

            // When
            val roles = service.getUserRoles("user123")

            // Then
            roles shouldHaveSize 2
            roles shouldContain "admin"
            roles shouldContain "user"
            coVerify { roleRepository.getRolesByUserCode("user123") }
        }

        it("should return empty list on repository error (fail-secure)") {
            // Given
            coEvery { roleRepository.getRolesByUserCode("user123") } throws RuntimeException("DB error")

            // When
            val roles = service.getUserRoles("user123")

            // Then
            roles.shouldBeEmpty()
        }
    }

    describe("hasAnyRole") {
        it("should return true when user has one of required roles") {
            // Given
            coEvery { roleRepository.getRolesByUserCode("user123") } returns listOf("admin", "user")

            // When
            val hasRole = service.hasAnyRole("user123", listOf("admin", "moderator"))

            // Then
            hasRole shouldBe true
        }

        it("should return false when user has no required roles") {
            // Given
            coEvery { roleRepository.getRolesByUserCode("user123") } returns listOf("user")

            // When
            val hasRole = service.hasAnyRole("user123", listOf("admin", "moderator"))

            // Then
            hasRole shouldBe false
        }

        it("should return false when user has no roles") {
            // Given
            coEvery { roleRepository.getRolesByUserCode("user123") } returns emptyList()

            // When
            val hasRole = service.hasAnyRole("user123", listOf("admin"))

            // Then
            hasRole shouldBe false
        }

        it("should be case-insensitive for role comparison") {
            // Given
            coEvery { roleRepository.getRolesByUserCode("user123") } returns listOf("admin")

            // When
            val hasRole = service.hasAnyRole("user123", listOf("ADMIN"))

            // Then
            hasRole shouldBe true
        }

        it("should return false on repository error (fail-secure)") {
            // Given
            coEvery { roleRepository.getRolesByUserCode("user123") } throws RuntimeException("DB error")

            // When
            val hasRole = service.hasAnyRole("user123", listOf("admin"))

            // Then
            hasRole shouldBe false
        }
    }

    describe("hasAllRoles") {
        it("should return true when user has all required roles") {
            // Given
            coEvery { roleRepository.getRolesByUserCode("user123") } returns listOf("admin", "user", "moderator")

            // When
            val hasAll = service.hasAllRoles("user123", listOf("admin", "user"))

            // Then
            hasAll shouldBe true
        }

        it("should return false when user is missing one required role") {
            // Given
            coEvery { roleRepository.getRolesByUserCode("user123") } returns listOf("admin")

            // When
            val hasAll = service.hasAllRoles("user123", listOf("admin", "moderator"))

            // Then
            hasAll shouldBe false
        }

        it("should be case-insensitive for role comparison") {
            // Given
            coEvery { roleRepository.getRolesByUserCode("user123") } returns listOf("admin", "user")

            // When
            val hasAll = service.hasAllRoles("user123", listOf("ADMIN", "USER"))

            // Then
            hasAll shouldBe true
        }

        it("should return false on repository error (fail-secure)") {
            // Given
            coEvery { roleRepository.getRolesByUserCode("user123") } throws RuntimeException("DB error")

            // When
            val hasAll = service.hasAllRoles("user123", listOf("admin"))

            // Then
            hasAll shouldBe false
        }
    }

    describe("assignRole") {
        it("should assign role to user") {
            // Given
            coEvery { roleRepository.assignRoleToUser("user123", "admin") } returns true

            // When
            val assigned = service.assignRole("user123", "admin")

            // Then
            assigned shouldBe true
            coVerify { roleRepository.assignRoleToUser("user123", "admin") }
        }

        it("should return false when role already assigned") {
            // Given
            coEvery { roleRepository.assignRoleToUser("user123", "admin") } returns false

            // When
            val assigned = service.assignRole("user123", "admin")

            // Then
            assigned shouldBe false
        }
    }

    describe("removeRole") {
        it("should remove role from user") {
            // Given
            coEvery { roleRepository.removeRoleFromUser("user123", "admin") } returns true

            // When
            val removed = service.removeRole("user123", "admin")

            // Then
            removed shouldBe true
            coVerify { roleRepository.removeRoleFromUser("user123", "admin") }
        }

        it("should return false when role not assigned") {
            // Given
            coEvery { roleRepository.removeRoleFromUser("user123", "admin") } returns false

            // When
            val removed = service.removeRole("user123", "admin")

            // Then
            removed shouldBe false
        }
    }
})


