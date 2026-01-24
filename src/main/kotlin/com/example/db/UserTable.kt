package com.example.db

import org.jetbrains.exposed.dao.id.LongIdTable
import org.jetbrains.exposed.sql.javatime.date
import org.jetbrains.exposed.sql.javatime.timestamp

/**
 * Exposed table definition for Users.
 * Maps to the User entity with auto-increment primary key.
 */
object UserTable : LongIdTable("users") {
    val code = varchar("code", 50).uniqueIndex()
    val firstName = varchar("first_name", 100)
    val lastName = varchar("last_name", 100)
    val dayOfBirth = date("day_of_birth")
    val createdAt = timestamp("created_at")
    val updatedAt = timestamp("updated_at")
}
