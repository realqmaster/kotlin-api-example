package com.example.services

import com.example.models.User

/**
 * Service interface for User business logic.
 * Handles validation and business rules.
 */
interface UserService {

    /**
     * Create a new user with validation.
     * @param user User to create
     * @return Created user
     * @throws ValidationException if validation fails
     */
    suspend fun createUser(user: User): User

    /**
     * Get user by ID.
     * @param id User ID
     * @return User
     * @throws UserNotFoundException if user not found
     */
    suspend fun getUserById(id: Long): User

    /**
     * Get all users.
     * @return List of all users
     */
    suspend fun getAllUsers(): List<User>

    /**
     * Update existing user with validation.
     * @param id User ID
     * @param user Updated user data
     * @return Updated user
     * @throws UserNotFoundException if user not found
     * @throws ValidationException if validation fails
     */
    suspend fun updateUser(id: Long, user: User): User

    /**
     * Delete user by ID.
     * @param id User ID
     * @throws UserNotFoundException if user not found
     */
    suspend fun deleteUser(id: Long)

    /**
     * Search users by criteria.
     * @param firstName Optional first name filter
     * @param lastName Optional last name filter
     * @return List of matching users
     */
    suspend fun searchUsers(firstName: String? = null, lastName: String? = null): List<User>
}
