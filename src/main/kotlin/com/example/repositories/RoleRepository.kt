package com.example.repositories

import com.example.models.Role

/**
 * Repository interface for Role and UserRole operations.
 * Provides data access methods for role management and user-role assignments.
 */
interface RoleRepository {

    /**
     * Get all available roles in the system.
     *
     * @return List of all roles
     */
    suspend fun getAllRoles(): List<Role>

    /**
     * Get a role by name.
     *
     * @param name Role name
     * @return Role if found, null otherwise
     */
    suspend fun getRoleByName(name: String): Role?

    /**
     * Create a new role.
     *
     * @param role Role to create
     * @return Created role
     */
    suspend fun createRole(role: Role): Role

    /**
     * Get all roles assigned to a specific user.
     *
     * @param userCode User's unique code
     * @return List of role names assigned to the user
     */
    suspend fun getRolesByUserCode(userCode: String): List<String>

    /**
     * Assign a role to a user.
     * Idempotent - won't create duplicate assignments.
     *
     * @param userCode User's unique code
     * @param roleName Name of the role to assign
     * @return true if role was assigned, false if already assigned
     */
    suspend fun assignRoleToUser(userCode: String, roleName: String): Boolean

    /**
     * Remove a role from a user.
     *
     * @param userCode User's unique code
     * @param roleName Name of the role to remove
     * @return true if role was removed, false if assignment didn't exist
     */
    suspend fun removeRoleFromUser(userCode: String, roleName: String): Boolean

    /**
     * Check if a user has a specific role.
     *
     * @param userCode User's unique code
     * @param roleName Name of the role to check
     * @return true if user has the role, false otherwise
     */
    suspend fun userHasRole(userCode: String, roleName: String): Boolean
}
