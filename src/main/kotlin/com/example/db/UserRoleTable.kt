package com.example.db

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.timestamp
import java.time.Instant

/**
 * Database table definition for User-Role mappings.
 * Represents the many-to-many relationship between users and roles.
 */
object UserRoleTable : Table("user_roles") {
    val id = integer("id").autoIncrement()
    val userCode = varchar("user_code", 50).references(UserTable.code)
    val roleName = varchar("role_name", 50).references(RoleTable.name)
    val assignedAt = timestamp("assigned_at").clientDefault { Instant.now() }

    override val primaryKey = PrimaryKey(id)

    init {
        uniqueIndex(userCode, roleName)
    }
}
