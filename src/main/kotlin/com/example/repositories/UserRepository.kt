package com.example.repositories

import com.example.models.User

/**
 * Repository interface for User CRUD operations.
 * Provides abstraction layer for data access.
 */
interface UserRepository {

    /**
     * Create a new user.
     * @param user User to create (id should be null)
     * @return Created user with generated id
     */
    suspend fun create(user: User): User

    /**
     * Find user by ID.
     * @param id User ID
     * @return User if found, null otherwise
     */
    suspend fun findById(id: Long): User?

    /**
     * Find all users.
     * @return List of all users
     */
    suspend fun findAll(): List<User>

    /**
     * Update existing user.
     * @param id User ID to update
     * @param user Updated user data
     * @return Updated user if found, null otherwise
     */
    suspend fun update(id: Long, user: User): User?

    /**
     * Delete user by ID.
     * @param id User ID to delete
     * @return true if deleted, false if not found
     */
    suspend fun delete(id: Long): Boolean

    /**
     * Search users by first name and/or last name.
     * @param firstName Optional first name filter
     * @param lastName Optional last name filter
     * @return List of matching users
     */
    suspend fun search(firstName: String? = null, lastName: String? = null): List<User>
}
