package com.example.db

import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction
import org.slf4j.LoggerFactory

/**
 * Database configuration and connection management.
 * Uses H2 in-memory database for development and testing.
 */
object DatabaseConfig {
    private val logger = LoggerFactory.getLogger(DatabaseConfig::class.java)

    /**
     * Initialize database connection and create schema.
     */
    fun init() {
        logger.info("Initializing database connection...")

        Database.connect(
            url = "jdbc:h2:mem:test;DB_CLOSE_DELAY=-1;MODE=PostgreSQL",
            driver = "org.h2.Driver",
            user = "sa",
            password = ""
        )

        transaction {
            logger.info("Creating database schema...")
            SchemaUtils.create(UserTable)
            logger.info("Database schema created successfully")
        }
    }

    /**
     * Drop all tables (useful for testing).
     */
    fun dropTables() {
        transaction {
            SchemaUtils.drop(UserTable)
        }
    }
}
