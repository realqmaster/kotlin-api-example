package com.example.services

/**
 * Service interface for authorization logic.
 * Handles role validation and permission checking.
 */
interface AuthorizationService {

    /**
     * Get all roles assigned to a user.
     *
     * @param userCode User's unique code
     * @return List of role names
     */
    suspend fun getUserRoles(userCode: String): List<String>

    /**
     * Check if user has any of the required roles (OR logic).
     *
     * @param userCode User's unique code
     * @param requiredRoles List of roles, user must have at least one
     * @return true if user has any of the required roles, false otherwise
     */
    suspend fun hasAnyRole(userCode: String, requiredRoles: List<String>): Boolean

    /**
     * Check if user has all of the required roles (AND logic).
     *
     * @param userCode User's unique code
     * @param requiredRoles List of roles, user must have all
     * @return true if user has all required roles, false otherwise
     */
    suspend fun hasAllRoles(userCode: String, requiredRoles: List<String>): Boolean

    /**
     * Assign a role to a user.
     *
     * @param userCode User's unique code
     * @param roleName Role to assign
     * @return true if role was assigned, false if already assigned
     */
    suspend fun assignRole(userCode: String, roleName: String): Boolean

    /**
     * Remove a role from a user.
     *
     * @param userCode User's unique code
     * @param roleName Role to remove
     * @return true if role was removed, false if not assigned
     */
    suspend fun removeRole(userCode: String, roleName: String): Boolean
}
