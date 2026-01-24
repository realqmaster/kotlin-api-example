package com.example.repositories

import com.example.db.RoleTable
import com.example.db.UserRoleTable
import com.example.models.Role
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import org.slf4j.LoggerFactory
import java.time.Instant

/**
 * Implementation of RoleRepository using Exposed ORM.
 * All operations are executed in suspended transactions.
 */
class RoleRepositoryImpl : RoleRepository {

    private val logger = LoggerFactory.getLogger(RoleRepositoryImpl::class.java)

    /**
     * Execute database query in a suspended transaction.
     */
    private suspend fun <T> dbQuery(block: suspend () -> T): T =
        newSuspendedTransaction { block() }

    /**
     * Map ResultRow to Role entity.
     */
    private fun ResultRow.toRole() = Role(
        name = this[RoleTable.name],
        description = this[RoleTable.description],
        createdAt = this[RoleTable.createdAt]
    )

    override suspend fun getAllRoles(): List<Role> = dbQuery {
        logger.debug("Getting all roles")

        val roles = RoleTable
            .selectAll()
            .map { it.toRole() }

        logger.debug("Found {} roles", roles.size)
        roles
    }

    override suspend fun getRoleByName(name: String): Role? = dbQuery {
        logger.debug("Getting role by name: {}", name)

        RoleTable
            .selectAll()
            .where { RoleTable.name.lowerCase() eq name.lowercase() }
            .singleOrNull()
            ?.toRole()
            ?.also { logger.debug("Role found: {}", name) }
            ?: run {
                logger.debug("Role not found: {}", name)
                null
            }
    }

    override suspend fun createRole(role: Role): Role = dbQuery {
        logger.debug("Creating role: name={}", role.name)

        val now = Instant.now()
        RoleTable.insert {
            it[name] = role.name
            it[description] = role.description
            it[createdAt] = now
        }

        logger.info("Role created: {}", role.name)

        role.copy(createdAt = now)
    }

    override suspend fun getRolesByUserCode(userCode: String): List<String> = dbQuery {
        logger.debug("Getting roles for user: {}", userCode)

        val roles = UserRoleTable
            .selectAll()
            .where { UserRoleTable.userCode eq userCode }
            .map { it[UserRoleTable.roleName] }

        logger.debug("Found {} roles for user {}", roles.size, userCode)
        roles
    }

    override suspend fun assignRoleToUser(userCode: String, roleName: String): Boolean = dbQuery {
        logger.debug("Assigning role {} to user {}", roleName, userCode)

        // Check if assignment already exists
        val existing = UserRoleTable
            .selectAll()
            .where {
                (UserRoleTable.userCode eq userCode) and
                (UserRoleTable.roleName.lowerCase() eq roleName.lowercase())
            }
            .count() > 0

        if (existing) {
            logger.debug("Role assignment already exists: user={}, role={}", userCode, roleName)
            return@dbQuery false
        }

        // Create assignment
        val now = Instant.now()
        UserRoleTable.insert {
            it[UserRoleTable.userCode] = userCode
            it[UserRoleTable.roleName] = roleName
            it[assignedAt] = now
        }

        logger.info("Role assigned: user={}, role={}", userCode, roleName)
        true
    }

    override suspend fun removeRoleFromUser(userCode: String, roleName: String): Boolean = dbQuery {
        logger.debug("Removing role {} from user {}", roleName, userCode)

        val deleted = UserRoleTable.deleteWhere {
            (UserRoleTable.userCode eq userCode) and
            (UserRoleTable.roleName.lowerCase() eq roleName.lowercase())
        } > 0

        if (deleted) {
            logger.info("Role removed: user={}, role={}", userCode, roleName)
        } else {
            logger.debug("Role assignment not found: user={}, role={}", userCode, roleName)
        }

        deleted
    }

    override suspend fun userHasRole(userCode: String, roleName: String): Boolean = dbQuery {
        logger.debug("Checking if user {} has role {}", userCode, roleName)

        val hasRole = UserRoleTable
            .selectAll()
            .where {
                (UserRoleTable.userCode eq userCode) and
                (UserRoleTable.roleName.lowerCase() eq roleName.lowercase())
            }
            .count() > 0

        logger.debug("User {} has role {}: {}", userCode, roleName, hasRole)
        hasRole
    }
}
