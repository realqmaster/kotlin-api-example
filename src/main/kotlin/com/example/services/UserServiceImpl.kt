package com.example.services

import com.example.exceptions.UserNotFoundException
import com.example.exceptions.ValidationException
import com.example.models.User
import com.example.repositories.UserRepository
import org.slf4j.LoggerFactory
import java.time.LocalDate

/**
 * Implementation of UserService with validation logic.
 */
class UserServiceImpl(private val repository: UserRepository) : UserService {

    private val logger = LoggerFactory.getLogger(UserServiceImpl::class.java)

    /**
     * Validate user data.
     */
    private fun validateUser(user: User) {
        if (user.code.isBlank()) {
            throw ValidationException("User code is required and cannot be blank")
        }

        if (user.code.length > 50) {
            throw ValidationException("User code cannot exceed 50 characters")
        }

        if (user.firstName.isBlank()) {
            throw ValidationException("First name is required and cannot be blank")
        }

        if (user.firstName.length > 100) {
            throw ValidationException("First name cannot exceed 100 characters")
        }

        if (user.lastName.isBlank()) {
            throw ValidationException("Last name is required and cannot be blank")
        }

        if (user.lastName.length > 100) {
            throw ValidationException("Last name cannot exceed 100 characters")
        }

        if (user.dayOfBirth.isAfter(LocalDate.now())) {
            throw ValidationException("Date of birth cannot be in the future")
        }

        if (user.dayOfBirth.isBefore(LocalDate.of(1900, 1, 1))) {
            throw ValidationException("Date of birth cannot be before year 1900")
        }
    }

    override suspend fun createUser(user: User): User {
        logger.info("Creating user: code={}, firstName={}, lastName={}", user.code, user.firstName, user.lastName)

        validateUser(user)

        return repository.create(user).also {
            logger.info("User created successfully with id={}, code={}", it.id, it.code)
        }
    }

    override suspend fun getUserById(id: Long): User {
        logger.debug("Getting user by id={}", id)

        return repository.findById(id)
            ?: throw UserNotFoundException(id).also {
                logger.warn("User not found: id={}", id)
            }
    }

    override suspend fun getAllUsers(): List<User> {
        logger.debug("Getting all users")

        return repository.findAll().also {
            logger.debug("Retrieved {} users", it.size)
        }
    }

    override suspend fun updateUser(id: Long, user: User): User {
        logger.info("Updating user: id={}", id)

        validateUser(user)

        return repository.update(id, user)
            ?: throw UserNotFoundException(id).also {
                logger.warn("User not found for update: id={}", id)
            }
    }

    override suspend fun deleteUser(id: Long) {
        logger.info("Deleting user: id={}", id)

        val deleted = repository.delete(id)

        if (!deleted) {
            throw UserNotFoundException(id).also {
                logger.warn("User not found for deletion: id={}", id)
            }
        }

        logger.info("User deleted successfully: id={}", id)
    }

    override suspend fun searchUsers(firstName: String?, lastName: String?): List<User> {
        logger.debug("Searching users: firstName={}, lastName={}", firstName, lastName)

        return repository.search(firstName, lastName).also {
            logger.debug("Search returned {} users", it.size)
        }
    }
}
