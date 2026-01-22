package com.example.routes

import com.example.configureTestApplication
import com.example.db.DatabaseConfig
import com.example.dto.CreateUserRequest
import com.example.dto.UpdateUserRequest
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
 * Integration tests for User routes.
 */
class UserRoutesTest : StringSpec({

    isolationMode = IsolationMode.InstancePerLeaf

    beforeTest {
        DatabaseConfig.init()
    }

    afterTest {
        DatabaseConfig.dropTables()
        stopKoin()
    }

    "POST /users should create new user" {
        testApplication {
            application { configureTestApplication() }

            val client = createClient {
                install(ContentNegotiation) {
                    json()
                }
            }

            val response = client.post("/users") {
                contentType(ContentType.Application.Json)
                setBody(CreateUserRequest(
                    firstName = "John",
                    lastName = "Doe",
                    dayOfBirth = "1990-01-15"
                ))
            }

            response.status shouldBe HttpStatusCode.Created
            val user = response.body<UserResponse>()
            user.id shouldNotBe null
            user.firstName shouldBe "John"
            user.lastName shouldBe "Doe"
            user.dayOfBirth shouldBe "1990-01-15"
        }
    }

    "GET /users/{id} should return user" {
        testApplication {
            application { configureTestApplication() }

            val client = createClient {
                install(ContentNegotiation) {
                    json()
                }
            }

            val created = client.post("/users") {
                contentType(ContentType.Application.Json)
                setBody(CreateUserRequest(
                    firstName = "Jane",
                    lastName = "Smith",
                    dayOfBirth = "1985-05-20"
                ))
            }.body<UserResponse>()

            val response = client.get("/users/${created.id}")

            response.status shouldBe HttpStatusCode.OK
            val user = response.body<UserResponse>()
            user.id shouldBe created.id
            user.firstName shouldBe "Jane"
            user.lastName shouldBe "Smith"
        }
    }

    "PUT /users/{id} should update user" {
        testApplication {
            application { configureTestApplication() }

            val client = createClient {
                install(ContentNegotiation) {
                    json()
                }
            }

            val created = client.post("/users") {
                contentType(ContentType.Application.Json)
                setBody(CreateUserRequest("Charlie", "Brown", "1995-11-05"))
            }.body<UserResponse>()

            val response = client.put("/users/${created.id}") {
                contentType(ContentType.Application.Json)
                setBody(UpdateUserRequest(
                    firstName = "Charles",
                    lastName = "Browning",
                    dayOfBirth = "1995-11-05"
                ))
            }

            response.status shouldBe HttpStatusCode.OK
            val updated = response.body<UserResponse>()
            updated.firstName shouldBe "Charles"
            updated.lastName shouldBe "Browning"
        }
    }

    "DELETE /users/{id} should delete user" {
        testApplication {
            application { configureTestApplication() }

            val client = createClient {
                install(ContentNegotiation) {
                    json()
                }
            }

            val created = client.post("/users") {
                contentType(ContentType.Application.Json)
                setBody(CreateUserRequest("David", "Delete", "1987-09-14"))
            }.body<UserResponse>()

            val deleteResponse = client.delete("/users/${created.id}")
            deleteResponse.status shouldBe HttpStatusCode.NoContent

            val getResponse = client.get("/users/${created.id}")
            getResponse.status shouldBe HttpStatusCode.NotFound
        }
    }
})
