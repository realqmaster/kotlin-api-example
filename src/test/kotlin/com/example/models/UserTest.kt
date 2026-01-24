package com.example.models

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import java.time.LocalDate

/**
 * Unit tests for User data class.
 */
class UserTest : StringSpec({

    "User should be created with valid data" {
        val user = User(code = "test123", firstName = "John",
            lastName = "Doe",
            dayOfBirth = LocalDate.of(1990, 1, 15)
        )

        user.firstName shouldBe "John"
        user.lastName shouldBe "Doe"
        user.dayOfBirth shouldBe LocalDate.of(1990, 1, 15)
        user.id shouldBe null
        user.createdAt shouldNotBe null
        user.updatedAt shouldNotBe null
    }

    "User should reject blank first name" {
        shouldThrow<IllegalArgumentException> {
            User(code = "test123", firstName = "",
                lastName = "Doe",
                dayOfBirth = LocalDate.of(1990, 1, 15)
            )
        }
    }

    "User should reject blank last name" {
        shouldThrow<IllegalArgumentException> {
            User(code = "test123", firstName = "John",
                lastName = "  ",
                dayOfBirth = LocalDate.of(1990, 1, 15)
            )
        }
    }

    "User should reject future date of birth" {
        shouldThrow<IllegalArgumentException> {
            User(code = "test123", firstName = "John",
                lastName = "Doe",
                dayOfBirth = LocalDate.now().plusDays(1)
            )
        }
    }

    "User should accept today as date of birth" {
        val user = User(code = "test123", firstName = "John",
            lastName = "Doe",
            dayOfBirth = LocalDate.now()
        )

        user.dayOfBirth shouldBe LocalDate.now()
    }

    "User with id should be valid" {
        val user = User(id = 1L, code = "test123", firstName = "Jane",
            lastName = "Smith",
            dayOfBirth = LocalDate.of(1985, 5, 20)
        )

        user.id shouldBe 1L
        user.firstName shouldBe "Jane"
    }
})


