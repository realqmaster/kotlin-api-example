package com.example.services

import com.example.exceptions.UserNotFoundException
import com.example.exceptions.ValidationException
import com.example.models.User
import com.example.repositories.UserRepository
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.time.LocalDate

/**
 * Unit tests for UserService with mocked repository.
 */
class UserServiceTest : StringSpec({

    val repository = mockk<UserRepository>()
    val service = UserServiceImpl(repository)

    "createUser should validate and create user" {
        val user = User(code = "test123", firstName = "John",
            lastName = "Doe",
            dayOfBirth = LocalDate.of(1990, 1, 15)
        )
        val createdUser = user.copy(id = 1L)

        coEvery { repository.create(user) } returns createdUser

        val result = service.createUser(user)

        result shouldBe createdUser
        coVerify { repository.create(user) }
    }

    "createUser should reject blank first name" {
        shouldThrow<IllegalArgumentException> {
            User(code = "test123", firstName = "",
                lastName = "Doe",
                dayOfBirth = LocalDate.of(1990, 1, 15)
            )
        }
    }

    "createUser should reject blank last name" {
        shouldThrow<IllegalArgumentException> {
            User(code = "test123", firstName = "John",
                lastName = "  ",
                dayOfBirth = LocalDate.of(1990, 1, 15)
            )
        }
    }

    "createUser should reject first name longer than 100 characters" {
        val user = User(code = "test123", firstName = "a".repeat(101),
            lastName = "Doe",
            dayOfBirth = LocalDate.of(1990, 1, 15)
        )

        shouldThrow<ValidationException> {
            service.createUser(user)
        }
    }

    "createUser should reject last name longer than 100 characters" {
        val user = User(code = "test123", firstName = "John",
            lastName = "a".repeat(101),
            dayOfBirth = LocalDate.of(1990, 1, 15)
        )

        shouldThrow<ValidationException> {
            service.createUser(user)
        }
    }

    "createUser should reject future date of birth" {
        shouldThrow<IllegalArgumentException> {
            User(code = "test123", firstName = "John",
                lastName = "Doe",
                dayOfBirth = LocalDate.now().plusDays(1)
            )
        }
    }

    "createUser should reject date of birth before 1900" {
        val user = User(code = "test123", firstName = "John",
            lastName = "Doe",
            dayOfBirth = LocalDate.of(1899, 12, 31)
        )

        shouldThrow<ValidationException> {
            service.createUser(user)
        }
    }

    "getUserById should return user when exists" {
        val user = User(id = 1L, code = "test123", firstName = "Jane",
            lastName = "Smith",
            dayOfBirth = LocalDate.of(1985, 5, 20)
        )

        coEvery { repository.findById(1L) } returns user

        val result = service.getUserById(1L)

        result shouldBe user
        coVerify { repository.findById(1L) }
    }

    "getUserById should throw UserNotFoundException when not found" {
        coEvery { repository.findById(999L) } returns null

        shouldThrow<UserNotFoundException> {
            service.getUserById(999L)
        }
    }

    "getAllUsers should return all users" {
        val users = listOf(
            User(id = 1L, code = "test123", firstName = "Alice", lastName = "Wonder", dayOfBirth = LocalDate.of(1992, 3, 10)),
            User(id = 2L, code = "test123", firstName = "Bob", lastName = "Builder", dayOfBirth = LocalDate.of(1988, 7, 25))
        )

        coEvery { repository.findAll() } returns users

        val result = service.getAllUsers()

        result shouldBe users
        coVerify { repository.findAll() }
    }

    "updateUser should validate and update user" {
        val user = User(code = "test123", firstName = "Charles",
            lastName = "Browning",
            dayOfBirth = LocalDate.of(1995, 11, 5)
        )
        val updatedUser = user.copy(id = 1L)

        coEvery { repository.update(1L, user) } returns updatedUser

        val result = service.updateUser(1L, user)

        result shouldBe updatedUser
        coVerify { repository.update(1L, user) }
    }

    "updateUser should throw UserNotFoundException when not found" {
        val user = User(code = "test123", firstName = "Nobody",
            lastName = "Here",
            dayOfBirth = LocalDate.of(1990, 1, 1)
        )

        coEvery { repository.update(999L, user) } returns null

        shouldThrow<UserNotFoundException> {
            service.updateUser(999L, user)
        }
    }

    "updateUser should validate user data" {
        val user = User(code = "test123", firstName = "a".repeat(101),
            lastName = "Valid",
            dayOfBirth = LocalDate.of(1990, 1, 1)
        )

        shouldThrow<ValidationException> {
            service.updateUser(1L, user)
        }
    }

    "deleteUser should delete existing user" {
        coEvery { repository.delete(1L) } returns true

        service.deleteUser(1L)

        coVerify { repository.delete(1L) }
    }

    "deleteUser should throw UserNotFoundException when not found" {
        coEvery { repository.delete(999L) } returns false

        shouldThrow<UserNotFoundException> {
            service.deleteUser(999L)
        }
    }

    "searchUsers should search by criteria" {
        val users = listOf(
            User(id = 1L, code = "test123", firstName = "Emma", lastName = "Watson", dayOfBirth = LocalDate.of(1990, 4, 15)),
            User(id = 2L, code = "test123", firstName = "Emily", lastName = "Stone", dayOfBirth = LocalDate.of(1988, 11, 6))
        )

        coEvery { repository.search("Em", null) } returns users

        val result = service.searchUsers(firstName = "Em")

        result shouldBe users
        coVerify { repository.search("Em", null) }
    }
})


