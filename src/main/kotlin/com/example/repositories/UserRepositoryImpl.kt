package com.example.repositories

import com.example.db.UserTable
import com.example.models.User
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import org.slf4j.LoggerFactory
import java.time.Instant

/**
 * Implementation of UserRepository using Exposed ORM.
 * All operations are executed in suspended transactions.
 */
class UserRepositoryImpl : UserRepository {

    private val logger = LoggerFactory.getLogger(UserRepositoryImpl::class.java)

    /**
     * Execute database query in a suspended transaction.
     */
    private suspend fun <T> dbQuery(block: suspend () -> T): T =
        newSuspendedTransaction { block() }

    /**
     * Map ResultRow to User entity.
     */
    private fun ResultRow.toUser() = User(
        id = this[UserTable.id].value,
        code = this[UserTable.code],
        firstName = this[UserTable.firstName],
        lastName = this[UserTable.lastName],
        dayOfBirth = this[UserTable.dayOfBirth],
        createdAt = this[UserTable.createdAt],
        updatedAt = this[UserTable.updatedAt]
    )

    override suspend fun create(user: User): User = dbQuery {
        logger.debug("Creating user: code={}, firstName={}, lastName={}", user.code, user.firstName, user.lastName)

        val now = Instant.now()
        val insertedId = UserTable.insertAndGetId {
            it[code] = user.code
            it[firstName] = user.firstName
            it[lastName] = user.lastName
            it[dayOfBirth] = user.dayOfBirth
            it[createdAt] = now
            it[updatedAt] = now
        }

        logger.info("User created with id={}, code={}", insertedId.value, user.code)

        user.copy(
            id = insertedId.value,
            createdAt = now,
            updatedAt = now
        )
    }

    override suspend fun findById(id: Long): User? = dbQuery {
        logger.debug("Finding user by id={}", id)

        UserTable
            .selectAll()
            .where { UserTable.id eq id }
            .singleOrNull()
            ?.toUser()
            ?.also { logger.debug("User found: id={}", id) }
            ?: run {
                logger.debug("User not found: id={}", id)
                null
            }
    }

    override suspend fun findAll(): List<User> = dbQuery {
        logger.debug("Finding all users")

        val users = UserTable
            .selectAll()
            .map { it.toUser() }

        logger.debug("Found {} users", users.size)
        users
    }

    override suspend fun update(id: Long, user: User): User? = dbQuery {
        logger.debug("Updating user: id={}", id)

        val existingUser = UserTable
            .selectAll()
            .where { UserTable.id eq id }
            .singleOrNull()
            ?.toUser()

        if (existingUser == null) {
            logger.warn("User not found for update: id={}", id)
            return@dbQuery null
        }

        val now = Instant.now()
        UserTable.update({ UserTable.id eq id }) {
            it[code] = user.code
            it[firstName] = user.firstName
            it[lastName] = user.lastName
            it[dayOfBirth] = user.dayOfBirth
            it[updatedAt] = now
        }

        logger.info("User updated: id={}", id)

        user.copy(
            id = id,
            createdAt = existingUser.createdAt,
            updatedAt = now
        )
    }

    override suspend fun delete(id: Long): Boolean = dbQuery {
        logger.debug("Deleting user: id={}", id)

        val deleted = UserTable.deleteWhere { UserTable.id eq id } > 0

        if (deleted) {
            logger.info("User deleted: id={}", id)
        } else {
            logger.warn("User not found for deletion: id={}", id)
        }

        deleted
    }

    override suspend fun search(firstName: String?, lastName: String?): List<User> = dbQuery {
        logger.debug("Searching users: firstName={}, lastName={}", firstName, lastName)

        var query = UserTable.selectAll()

        firstName?.let {
            query = query.andWhere { UserTable.firstName like "%$it%" }
        }

        lastName?.let {
            query = query.andWhere { UserTable.lastName like "%$it%" }
        }

        val users = query.map { it.toUser() }

        logger.debug("Search found {} users", users.size)
        users
    }
}
