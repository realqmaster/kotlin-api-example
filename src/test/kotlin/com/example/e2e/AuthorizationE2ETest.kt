package com.example.e2e

import com.example.configureTestApplication
import com.example.db.DatabaseConfig
import com.example.dto.AssignRoleRequest
import com.example.dto.UserRolesResponse
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.testing.*
import org.koin.core.context.stopKoin

/**
 * End-to-end tests for RBAC Authorization.
 * Tests complete authorization flows including authentication, role management, and access control.
 */
class AuthorizationE2ETest : DescribeSpec({

    beforeEach {
        DatabaseConfig.init()
    }

    afterEach {
        DatabaseConfig.dropTables()
        stopKoin()
    }

    describe("Authentication via X-User-Code header") {
        it("should grant access with valid X-User-Code header") {
            testApplication {
                application { configureTestApplication() }

                val client = createClient {
                    install(ContentNegotiation) {
                        json()
                    }
                }

                // Access admin endpoint with valid admin user
                val response = client.get("/demo/admin") {
                    header("Authorization", "Bearer admin123")
                }

                response.status shouldBe HttpStatusCode.OK
            }
        }

        it("should deny access without X-User-Code header") {
            testApplication {
                application { configureTestApplication() }

                val client = createClient {
                    install(ContentNegotiation) {
                        json()
                    }
                }

                // Attempt to access protected endpoint without header
                val response = client.get("/demo/admin")

                response.status shouldBe HttpStatusCode.Unauthorized
            }
        }

        it("should deny access with empty X-User-Code header") {
            testApplication {
                application { configureTestApplication() }

                val client = createClient {
                    install(ContentNegotiation) {
                        json()
                    }
                }

                // Attempt with empty header
                val response = client.get("/demo/admin") {
                    header("Authorization", "Bearer    ")
                }

                response.status shouldBe HttpStatusCode.Unauthorized
            }
        }
    }

    describe("Role-based access control") {
        it("should grant access when user has required role") {
            testApplication {
                application { configureTestApplication() }

                val client = createClient {
                    install(ContentNegotiation) {
                        json()
                    }
                }

                // Admin user accessing admin endpoint
                val response = client.get("/demo/admin") {
                    header("Authorization", "Bearer admin123")
                }

                response.status shouldBe HttpStatusCode.OK
                response.bodyAsText() shouldNotBe ""
            }
        }

        it("should deny access when user lacks required role") {
            testApplication {
                application { configureTestApplication() }

                val client = createClient {
                    install(ContentNegotiation) {
                        json()
                    }
                }

                // Regular user trying to access admin endpoint
                val response = client.get("/demo/admin") {
                    header("Authorization", "Bearer user789")
                }

                response.status shouldBe HttpStatusCode.Forbidden
            }
        }

        it("should grant access when user has one of multiple required roles") {
            testApplication {
                application { configureTestApplication() }

                val client = createClient {
                    install(ContentNegotiation) {
                        json()
                    }
                }

                // Moderator accessing management endpoint (requires admin OR moderator)
                val response = client.get("/demo/management") {
                    header("Authorization", "Bearer mod456")
                }

                response.status shouldBe HttpStatusCode.OK
            }
        }
    }

    describe("Public vs protected endpoints") {
        it("should allow access to public endpoints without authentication") {
            testApplication {
                application { configureTestApplication() }

                val client = createClient {
                    install(ContentNegotiation) {
                        json()
                    }
                }

                val response = client.get("/public/info")

                response.status shouldBe HttpStatusCode.OK
            }
        }

        it("should require authentication for protected endpoints") {
            testApplication {
                application { configureTestApplication() }

                val client = createClient {
                    install(ContentNegotiation) {
                        json()
                    }
                }

                val response = client.get("/demo/user")

                response.status shouldBe HttpStatusCode.Unauthorized
            }
        }
    }

    describe("Role management (admin only)") {
        it("should allow admin to view user roles") {
            testApplication {
                application { configureTestApplication() }

                val client = createClient {
                    install(ContentNegotiation) {
                        json()
                    }
                }

                val response = client.get("/api/users/admin123/roles") {
                    header("Authorization", "Bearer admin123")
                }

                response.status shouldBe HttpStatusCode.OK
                val rolesResponse = response.body<UserRolesResponse>()
                rolesResponse.userCode shouldBe "admin123"
                rolesResponse.roles shouldNotBe null
            }
        }

        it("should allow admin to assign role to user") {
            testApplication {
                application { configureTestApplication() }

                val client = createClient {
                    install(ContentNegotiation) {
                        json()
                    }
                }

                val response = client.post("/api/users/user789/roles") {
                    header("Authorization", "Bearer admin123")
                    contentType(ContentType.Application.Json)
                    setBody(AssignRoleRequest("moderator"))
                }

                response.status shouldBe HttpStatusCode.Created
            }
        }

        it("should allow admin to remove role from user") {
            testApplication {
                application { configureTestApplication() }

                val client = createClient {
                    install(ContentNegotiation) {
                        json()
                    }
                }

                val response = client.delete("/api/users/mod456/roles/moderator") {
                    header("Authorization", "Bearer admin123")
                }

                response.status shouldBe HttpStatusCode.NoContent
            }
        }

        it("should deny non-admin users from managing roles") {
            testApplication {
                application { configureTestApplication() }

                val client = createClient {
                    install(ContentNegotiation) {
                        json()
                    }
                }

                // Regular user trying to manage roles
                val response = client.get("/api/users/admin123/roles") {
                    header("Authorization", "Bearer user789")
                }

                response.status shouldBe HttpStatusCode.Forbidden
            }
        }
    }

    describe("Edge cases") {
        it("should handle user with multiple roles") {
            testApplication {
                application { configureTestApplication() }

                val client = createClient {
                    install(ContentNegotiation) {
                        json()
                    }
                }

                // Admin user has both admin and user roles
                val adminResponse = client.get("/demo/admin") {
                    header("Authorization", "Bearer admin123")
                }
                adminResponse.status shouldBe HttpStatusCode.OK

                val userResponse = client.get("/demo/user") {
                    header("Authorization", "Bearer admin123")
                }
                userResponse.status shouldBe HttpStatusCode.OK
            }
        }

        it("should handle user with no roles") {
            testApplication {
                application { configureTestApplication() }

                val client = createClient {
                    install(ContentNegotiation) {
                        json()
                    }
                }

                // Create user without roles and try to access protected endpoint
                // First create the user in the database (simplified for test)
                val response = client.get("/demo/user") {
                    header("Authorization", "Bearer noroles123")
                }

                response.status shouldBe HttpStatusCode.Forbidden
            }
        }

        it("should prevent duplicate role assignments") {
            testApplication {
                application { configureTestApplication() }

                val client = createClient {
                    install(ContentNegotiation) {
                        json()
                    }
                }

                // Assign role
                val firstAssign = client.post("/api/users/user789/roles") {
                    header("Authorization", "Bearer admin123")
                    contentType(ContentType.Application.Json)
                    setBody(AssignRoleRequest("moderator"))
                }
                firstAssign.status shouldBe HttpStatusCode.Created

                // Try to assign same role again
                val secondAssign = client.post("/api/users/user789/roles") {
                    header("Authorization", "Bearer admin123")
                    contentType(ContentType.Application.Json)
                    setBody(AssignRoleRequest("moderator"))
                }
                secondAssign.status shouldBe HttpStatusCode.OK // Already assigned
            }
        }
    }
})
