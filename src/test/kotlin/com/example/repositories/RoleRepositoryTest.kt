package com.example.repositories

import com.example.db.DatabaseConfig
import com.example.db.RoleTable
import com.example.db.UserTable
import com.example.models.Role
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.Instant

/**
 * Unit tests for RoleRepository.
 */
class RoleRepositoryTest : DescribeSpec({

    val repository = RoleRepositoryImpl()

    beforeEach {
        DatabaseConfig.init(seedDatabase = false)
    }

    afterEach {
        DatabaseConfig.dropTables()
    }

    describe("getAllRoles") {
        it("should return all roles") {
            // Given
            transaction {
                RoleTable.insert {
                    it[name] = "admin"
                    it[description] = "Administrator role"
                    it[createdAt] = Instant.now()
                }
                RoleTable.insert {
                    it[name] = "user"
                    it[description] = "Regular user role"
                    it[createdAt] = Instant.now()
                }
            }

            // When
            val roles = repository.getAllRoles()

            // Then
            roles shouldHaveSize 2
            roles.map { it.name } shouldContain "admin"
            roles.map { it.name } shouldContain "user"
        }

        it("should return empty list when no roles exist") {
            // When
            val roles = repository.getAllRoles()

            // Then
            roles.shouldBeEmpty()
        }
    }

    describe("getRoleByName") {
        it("should find role by name (case-insensitive)") {
            // Given
            val role = Role(name = "admin", description = "Admin role")
            repository.createRole(role)

            // When
            val found = repository.getRoleByName("ADMIN")

            // Then
            found shouldNotBe null
            found?.name shouldBe "admin"
        }

        it("should return null for non-existent role") {
            // When
            val found = repository.getRoleByName("nonexistent")

            // Then
            found shouldBe null
        }
    }

    describe("createRole") {
        it("should create a new role") {
            // Given
            val role = Role(name = "moderator", description = "Moderator role")

            // When
            val created = repository.createRole(role)

            // Then
            created.name shouldBe "moderator"
            created.description shouldBe "Moderator role"
            created.createdAt shouldNotBe null
        }
    }

    describe("getRolesByUserCode") {
        it("should return roles assigned to user") {
            // Given
            transaction {
                UserTable.insert {
                    it[code] = "user123"
                    it[firstName] = "John"
                    it[lastName] = "Doe"
                    it[dayOfBirth] = java.time.LocalDate.now()
                    it[createdAt] = Instant.now()
                    it[updatedAt] = Instant.now()
                }
                RoleTable.insert {
                    it[name] = "admin"
                    it[description] = "Admin"
                    it[createdAt] = Instant.now()
                }
                RoleTable.insert {
                    it[name] = "user"
                    it[description] = "User"
                    it[createdAt] = Instant.now()
                }
            }

            repository.assignRoleToUser("user123", "admin")
            repository.assignRoleToUser("user123", "user")

            // When
            val roles = repository.getRolesByUserCode("user123")

            // Then
            roles shouldHaveSize 2
            roles shouldContain "admin"
            roles shouldContain "user"
        }

        it("should return empty list for user with no roles") {
            // When
            val roles = repository.getRolesByUserCode("user999")

            // Then
            roles.shouldBeEmpty()
        }
    }

    describe("assignRoleToUser") {
        it("should assign role to user") {
            // Given
            transaction {
                UserTable.insert {
                    it[code] = "user123"
                    it[firstName] = "John"
                    it[lastName] = "Doe"
                    it[dayOfBirth] = java.time.LocalDate.now()
                    it[createdAt] = Instant.now()
                    it[updatedAt] = Instant.now()
                }
                RoleTable.insert {
                    it[name] = "admin"
                    it[description] = "Admin"
                    it[createdAt] = Instant.now()
                }
            }

            // When
            val assigned = repository.assignRoleToUser("user123", "admin")

            // Then
            assigned shouldBe true
            repository.userHasRole("user123", "admin") shouldBe true
        }

        it("should prevent duplicate role assignments (idempotent)") {
            // Given
            transaction {
                UserTable.insert {
                    it[code] = "user123"
                    it[firstName] = "John"
                    it[lastName] = "Doe"
                    it[dayOfBirth] = java.time.LocalDate.now()
                    it[createdAt] = Instant.now()
                    it[updatedAt] = Instant.now()
                }
                RoleTable.insert {
                    it[name] = "admin"
                    it[description] = "Admin"
                    it[createdAt] = Instant.now()
                }
            }

            repository.assignRoleToUser("user123", "admin")

            // When - try to assign same role again
            val assignedAgain = repository.assignRoleToUser("user123", "admin")

            // Then
            assignedAgain shouldBe false
        }

        it("should be case-insensitive for role names") {
            // Given
            transaction {
                UserTable.insert {
                    it[code] = "user123"
                    it[firstName] = "John"
                    it[lastName] = "Doe"
                    it[dayOfBirth] = java.time.LocalDate.now()
                    it[createdAt] = Instant.now()
                    it[updatedAt] = Instant.now()
                }
                RoleTable.insert {
                    it[name] = "admin"
                    it[description] = "Admin"
                    it[createdAt] = Instant.now()
                }
            }

            repository.assignRoleToUser("user123", "admin")

            // When - try with different case
            val assignedAgain = repository.assignRoleToUser("user123", "ADMIN")

            // Then
            assignedAgain shouldBe false
        }
    }

    describe("removeRoleFromUser") {
        it("should remove role from user") {
            // Given
            transaction {
                UserTable.insert {
                    it[code] = "user123"
                    it[firstName] = "John"
                    it[lastName] = "Doe"
                    it[dayOfBirth] = java.time.LocalDate.now()
                    it[createdAt] = Instant.now()
                    it[updatedAt] = Instant.now()
                }
                RoleTable.insert {
                    it[name] = "admin"
                    it[description] = "Admin"
                    it[createdAt] = Instant.now()
                }
            }

            repository.assignRoleToUser("user123", "admin")

            // When
            val removed = repository.removeRoleFromUser("user123", "admin")

            // Then
            removed shouldBe true
            repository.userHasRole("user123", "admin") shouldBe false
        }

        it("should return false when role assignment doesn't exist") {
            // When
            val removed = repository.removeRoleFromUser("user999", "admin")

            // Then
            removed shouldBe false
        }

        it("should be case-insensitive for role names") {
            // Given
            transaction {
                UserTable.insert {
                    it[code] = "user123"
                    it[firstName] = "John"
                    it[lastName] = "Doe"
                    it[dayOfBirth] = java.time.LocalDate.now()
                    it[createdAt] = Instant.now()
                    it[updatedAt] = Instant.now()
                }
                RoleTable.insert {
                    it[name] = "admin"
                    it[description] = "Admin"
                    it[createdAt] = Instant.now()
                }
            }

            repository.assignRoleToUser("user123", "admin")

            // When - remove with different case
            val removed = repository.removeRoleFromUser("user123", "ADMIN")

            // Then
            removed shouldBe true
        }
    }

    describe("userHasRole") {
        it("should return true when user has role") {
            // Given
            transaction {
                UserTable.insert {
                    it[code] = "user123"
                    it[firstName] = "John"
                    it[lastName] = "Doe"
                    it[dayOfBirth] = java.time.LocalDate.now()
                    it[createdAt] = Instant.now()
                    it[updatedAt] = Instant.now()
                }
                RoleTable.insert {
                    it[name] = "admin"
                    it[description] = "Admin"
                    it[createdAt] = Instant.now()
                }
            }

            repository.assignRoleToUser("user123", "admin")

            // When
            val hasRole = repository.userHasRole("user123", "admin")

            // Then
            hasRole shouldBe true
        }

        it("should return false when user doesn't have role") {
            // When
            val hasRole = repository.userHasRole("user999", "admin")

            // Then
            hasRole shouldBe false
        }

        it("should be case-insensitive") {
            // Given
            transaction {
                UserTable.insert {
                    it[code] = "user123"
                    it[firstName] = "John"
                    it[lastName] = "Doe"
                    it[dayOfBirth] = java.time.LocalDate.now()
                    it[createdAt] = Instant.now()
                    it[updatedAt] = Instant.now()
                }
                RoleTable.insert {
                    it[name] = "admin"
                    it[description] = "Admin"
                    it[createdAt] = Instant.now()
                }
            }

            repository.assignRoleToUser("user123", "admin")

            // When
            val hasRole = repository.userHasRole("user123", "ADMIN")

            // Then
            hasRole shouldBe true
        }
    }
})


