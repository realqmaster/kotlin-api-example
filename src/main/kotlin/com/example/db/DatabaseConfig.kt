package com.example.db

import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.slf4j.LoggerFactory
import java.time.Instant
import java.time.LocalDate

/**
 * Database configuration and connection management.
 * Uses H2 in-memory database for development and testing.
 */
object DatabaseConfig {
    private val logger = LoggerFactory.getLogger(DatabaseConfig::class.java)

    /**
     * Initialize database connection and create schema.
     * @param seedDatabase if true, seed the database with initial data
     */
    fun init(seedDatabase: Boolean = true) {
        logger.info("Initializing database connection...")

        Database.connect(
            url = "jdbc:h2:mem:test;DB_CLOSE_DELAY=-1;MODE=PostgreSQL",
            driver = "org.h2.Driver",
            user = "sa",
            password = ""
        )

        transaction {
            logger.info("Creating database schema...")
            SchemaUtils.create(UserTable, RoleTable, UserRoleTable)
            logger.info("Database schema created successfully")

            if (seedDatabase) {
                seedData()
            }
        }
    }

    /**
     * Seed database with initial data for testing and demonstration.
     */
    private fun seedData() {
        logger.info("Seeding database with initial data...")

        // Check if data already exists
        val existingUsers = UserTable.selectAll().count()
        if (existingUsers > 0) {
            logger.info("Database already contains data, skipping seed")
            return
        }

        val now = Instant.now()
        val today = LocalDate.now()

        // Create sample users
        val adminUserId = UserTable.insert {
            it[code] = "admin123"
            it[firstName] = "Admin"
            it[lastName] = "User"
            it[dayOfBirth] = today.minusYears(30)
            it[createdAt] = now
            it[updatedAt] = now
        } get UserTable.id

        val moderatorUserId = UserTable.insert {
            it[code] = "mod456"
            it[firstName] = "Moderator"
            it[lastName] = "User"
            it[dayOfBirth] = today.minusYears(25)
            it[createdAt] = now
            it[updatedAt] = now
        } get UserTable.id

        val regularUserId = UserTable.insert {
            it[code] = "user789"
            it[firstName] = "Regular"
            it[lastName] = "User"
            it[dayOfBirth] = today.minusYears(20)
            it[createdAt] = now
            it[updatedAt] = now
        } get UserTable.id

        logger.info("Created sample users: admin123, mod456, user789")

        // Create standard roles
        RoleTable.insert {
            it[name] = "admin"
            it[description] = "Administrator with full access"
            it[createdAt] = now
        }

        RoleTable.insert {
            it[name] = "moderator"
            it[description] = "Moderator with content management access"
            it[createdAt] = now
        }

        RoleTable.insert {
            it[name] = "user"
            it[description] = "Regular user with basic access"
            it[createdAt] = now
        }

        logger.info("Created standard roles: admin, moderator, user")

        // Assign roles to users
        UserRoleTable.insert {
            it[userCode] = "admin123"
            it[roleName] = "admin"
            it[assignedAt] = now
        }

        UserRoleTable.insert {
            it[userCode] = "admin123"
            it[roleName] = "user"
            it[assignedAt] = now
        }

        UserRoleTable.insert {
            it[userCode] = "mod456"
            it[roleName] = "moderator"
            it[assignedAt] = now
        }

        UserRoleTable.insert {
            it[userCode] = "mod456"
            it[roleName] = "user"
            it[assignedAt] = now
        }

        UserRoleTable.insert {
            it[userCode] = "user789"
            it[roleName] = "user"
            it[assignedAt] = now
        }

        logger.info("Assigned roles to users:")
        logger.info("  - admin123: admin, user")
        logger.info("  - mod456: moderator, user")
        logger.info("  - user789: user")
        logger.info("Database seeding completed successfully")
    }

    /**
     * Drop all tables (useful for testing).
     */
    fun dropTables() {
        transaction {
            SchemaUtils.drop(UserRoleTable, RoleTable, UserTable)
        }
    }
}
