package com.example.db

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.timestamp
import java.time.Instant

/**
 * Database table definition for Roles.
 * Stores available role definitions in the system.
 */
object RoleTable : Table("roles") {
    val name = varchar("name", 50)
    val description = varchar("description", 255).nullable()
    val createdAt = timestamp("created_at").clientDefault { Instant.now() }

    override val primaryKey = PrimaryKey(name)
}
