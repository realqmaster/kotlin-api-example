package com.example.routes

import com.example.dto.CreateUserRequest
import com.example.dto.UpdateUserRequest
import com.example.dto.UserResponse
import com.example.models.User
import com.example.services.UserService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.koin.ktor.ext.inject
import java.time.LocalDate

/**
 * User API routes.
 * Implements CRUD operations for User entity.
 */
fun Route.userRoutes() {
    val userService by inject<UserService>()

    route("/users") {

        // POST /users - Create new user
        post {
            val request = call.receive<CreateUserRequest>()

            val user = User(
                code = request.code,
                firstName = request.firstName,
                lastName = request.lastName,
                dayOfBirth = LocalDate.parse(request.dayOfBirth)
            )

            val created = userService.createUser(user)
            call.respond(HttpStatusCode.Created, created.toResponse())
        }

        // GET /users - Get all users or search
        get {
            val firstName = call.request.queryParameters["firstName"]
            val lastName = call.request.queryParameters["lastName"]

            val users = if (firstName != null || lastName != null) {
                userService.searchUsers(firstName, lastName)
            } else {
                userService.getAllUsers()
            }

            call.respond(users.map { it.toResponse() })
        }

        // GET /users/{id} - Get user by ID
        get("/{id}") {
            val id = call.parameters["id"]?.toLongOrNull()
                ?: return@get call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid user ID"))

            val user = userService.getUserById(id)
            call.respond(user.toResponse())
        }

        // PUT /users/{id} - Update user
        put("/{id}") {
            val id = call.parameters["id"]?.toLongOrNull()
                ?: return@put call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid user ID"))

            val request = call.receive<UpdateUserRequest>()

            val user = User(
                code = request.code,
                firstName = request.firstName,
                lastName = request.lastName,
                dayOfBirth = LocalDate.parse(request.dayOfBirth)
            )

            val updated = userService.updateUser(id, user)
            call.respond(updated.toResponse())
        }

        // DELETE /users/{id} - Delete user
        delete("/{id}") {
            val id = call.parameters["id"]?.toLongOrNull()
                ?: return@delete call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid user ID"))

            userService.deleteUser(id)
            call.respond(HttpStatusCode.NoContent)
        }
    }
}

/**
 * Convert User model to UserResponse DTO.
 */
private fun User.toResponse() = UserResponse(
    id = id!!,
    code = code,
    firstName = firstName,
    lastName = lastName,
    dayOfBirth = dayOfBirth.toString(),
    createdAt = createdAt.toString(),
    updatedAt = updatedAt.toString()
)
