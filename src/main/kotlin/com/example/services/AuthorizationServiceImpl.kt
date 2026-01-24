package com.example.services

import com.example.repositories.RoleRepository
import org.slf4j.LoggerFactory

/**
 * Implementation of AuthorizationService.
 * Provides authorization logic with audit logging.
 */
class AuthorizationServiceImpl(
    private val roleRepository: RoleRepository
) : AuthorizationService {

    private val logger = LoggerFactory.getLogger(AuthorizationServiceImpl::class.java)

    override suspend fun getUserRoles(userCode: String): List<String> {
        logger.debug("Getting roles for user: {}", userCode)

        return try {
            val roles = roleRepository.getRolesByUserCode(userCode)
            logger.debug("User {} has {} roles: {}", userCode, roles.size, roles)
            roles
        } catch (e: Exception) {
            logger.error("Failed to get roles for user {}: {}", userCode, e.message, e)
            // Fail-secure: return empty list on error
            emptyList()
        }
    }

    override suspend fun hasAnyRole(userCode: String, requiredRoles: List<String>): Boolean {
        logger.debug("Checking if user {} has any of roles: {}", userCode, requiredRoles)

        return try {
            val userRoles = roleRepository.getRolesByUserCode(userCode)
            val hasAny = requiredRoles.any { required ->
                userRoles.any { it.equals(required, ignoreCase = true) }
            }

            logger.info(
                "Authorization decision: user={}, requiredRoles={}, userRoles={}, granted={}",
                userCode, requiredRoles, userRoles, hasAny
            )

            hasAny
        } catch (e: Exception) {
            logger.error(
                "Authorization check failed for user {}: {}. Denying access (fail-secure).",
                userCode, e.message, e
            )
            // Fail-secure: deny access on error
            false
        }
    }

    override suspend fun hasAllRoles(userCode: String, requiredRoles: List<String>): Boolean {
        logger.debug("Checking if user {} has all roles: {}", userCode, requiredRoles)

        return try {
            val userRoles = roleRepository.getRolesByUserCode(userCode)
            val hasAll = requiredRoles.all { required ->
                userRoles.any { it.equals(required, ignoreCase = true) }
            }

            logger.info(
                "Authorization decision (all): user={}, requiredRoles={}, userRoles={}, granted={}",
                userCode, requiredRoles, userRoles, hasAll
            )

            hasAll
        } catch (e: Exception) {
            logger.error(
                "Authorization check failed for user {}: {}. Denying access (fail-secure).",
                userCode, e.message, e
            )
            // Fail-secure: deny access on error
            false
        }
    }

    override suspend fun assignRole(userCode: String, roleName: String): Boolean {
        logger.info("Assigning role {} to user {}", roleName, userCode)

        return try {
            val assigned = roleRepository.assignRoleToUser(userCode, roleName)
            if (assigned) {
                logger.info("Role {} assigned to user {}", roleName, userCode)
            } else {
                logger.debug("Role {} already assigned to user {}", roleName, userCode)
            }
            assigned
        } catch (e: Exception) {
            logger.error("Failed to assign role {} to user {}: {}", roleName, userCode, e.message, e)
            throw e
        }
    }

    override suspend fun removeRole(userCode: String, roleName: String): Boolean {
        logger.info("Removing role {} from user {}", roleName, userCode)

        return try {
            val removed = roleRepository.removeRoleFromUser(userCode, roleName)
            if (removed) {
                logger.info("Role {} removed from user {}", roleName, userCode)
            } else {
                logger.debug("Role {} not assigned to user {}", roleName, userCode)
            }
            removed
        } catch (e: Exception) {
            logger.error("Failed to remove role {} from user {}: {}", roleName, userCode, e.message, e)
            throw e
        }
    }
}
