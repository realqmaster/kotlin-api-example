package com.example.e2e

import com.example.configureTestApplication
import com.example.db.DatabaseConfig
import com.example.dto.CreateUserRequest
import com.example.dto.UserResponse
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.testing.*
import org.koin.core.context.stopKoin

/**
 * End-to-end tests covering complete user workflows.
 */
class UserE2ETest : StringSpec({

    isolationMode = IsolationMode.InstancePerLeaf

    beforeTest {
        DatabaseConfig.init(seedDatabase = false)
    }

    afterTest {
        DatabaseConfig.dropTables()
        stopKoin()
    }

    "US1: Complete CRUD workflow for user management" {
        testApplication {
            application { configureTestApplication() }

            val client = createClient {
                install(ContentNegotiation) {
                    json()
                }
            }

            // Create a new user
            val createResponse = client.post("/api/users") {
                contentType(ContentType.Application.Json)
                setBody(CreateUserRequest(
                    code = "john123",
                    firstName = "John",
                    lastName = "Doe",
                    dayOfBirth = "1990-01-15"
                ))
            }

            createResponse.status shouldBe HttpStatusCode.Created
            val createdUser = createResponse.body<UserResponse>()
            createdUser.id shouldNotBe null
            val userId = createdUser.id

            // Read the created user
            val readResponse = client.get("/api/users/$userId")
            readResponse.status shouldBe HttpStatusCode.OK

            // Delete the user
            val deleteResponse = client.delete("/api/users/$userId")
            deleteResponse.status shouldBe HttpStatusCode.NoContent

            // Verify user is deleted
            val notFoundResponse = client.get("/api/users/$userId")
            notFoundResponse.status shouldBe HttpStatusCode.NotFound
        }
    }

    "US2: Validation ensures data quality" {
        testApplication {
            application { configureTestApplication() }

            val client = createClient {
                install(ContentNegotiation) {
                    json()
                }
            }

            // Missing required field
            val missingFieldResponse = client.post("/api/users") {
                contentType(ContentType.Application.Json)
                setBody(CreateUserRequest(
                    code = "empty123",
                    firstName = "",
                    lastName = "Doe",
                    dayOfBirth = "1990-01-15"
                ))
            }

            missingFieldResponse.status shouldBe HttpStatusCode.BadRequest
        }
    }
})


