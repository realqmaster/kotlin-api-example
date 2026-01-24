package com.example.repositories

import com.example.db.DatabaseConfig
import com.example.models.User
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import java.time.LocalDate

/**
 * Integration tests for UserRepository.
 * Uses in-memory H2 database.
 */
class UserRepositoryTest : StringSpec({

    val repository = UserRepositoryImpl()

    beforeTest {
        DatabaseConfig.init(seedDatabase = false)
    }

    afterTest {
        DatabaseConfig.dropTables()
    }

    "create should insert user and return with generated id" {
        val user = User(code = "create-test", firstName = "John",
            lastName = "Doe",
            dayOfBirth = LocalDate.of(1990, 1, 15)
        )

        val created = repository.create(user)

        created.id shouldNotBe null
        created.firstName shouldBe "John"
        created.lastName shouldBe "Doe"
        created.dayOfBirth shouldBe LocalDate.of(1990, 1, 15)
        created.createdAt shouldNotBe null
        created.updatedAt shouldNotBe null
    }

    "findById should return user when exists" {
        val user = User(code = "findbyid-test", firstName = "Jane",
            lastName = "Smith",
            dayOfBirth = LocalDate.of(1985, 5, 20)
        )
        val created = repository.create(user)

        val found = repository.findById(created.id!!)

        found shouldNotBe null
        found?.id shouldBe created.id
        found?.firstName shouldBe "Jane"
        found?.lastName shouldBe "Smith"
    }

    "findById should return null when user does not exist" {
        val found = repository.findById(999L)

        found shouldBe null
    }

    "findAll should return all users" {
        val user1 = User(code = "findall-alice", firstName = "Alice", lastName = "Wonder", dayOfBirth = LocalDate.of(1992, 3, 10))
        val user2 = User(code = "findall-bob", firstName = "Bob", lastName = "Builder", dayOfBirth = LocalDate.of(1988, 7, 25))

        repository.create(user1)
        repository.create(user2)

        val allUsers = repository.findAll()

        allUsers shouldHaveSize 2
        allUsers.map { it.firstName } shouldContainExactlyInAnyOrder listOf("Alice", "Bob")
    }

    "findAll should return empty list when no users exist" {
        val allUsers = repository.findAll()

        allUsers shouldHaveSize 0
    }

    "update should modify existing user" {
        val user = User(code = "update-test", firstName = "Charlie", lastName = "Brown", dayOfBirth = LocalDate.of(1995, 11, 5))
        val created = repository.create(user)

        // Wait to ensure updatedAt will be different
        Thread.sleep(100)

        val updated = repository.update(
            created.id!!,
            user.copy(firstName = "Charles", lastName = "Browning")
        )

        updated shouldNotBe null
        updated?.id shouldBe created.id
        updated?.firstName shouldBe "Charles"
        updated?.lastName shouldBe "Browning"
        // createdAt should be approximately the same (within 1 second due to DB precision)
        updated?.createdAt?.epochSecond shouldBe created.createdAt.epochSecond
        // updatedAt should be equal or greater
        updated?.updatedAt?.let { it >= created.updatedAt } shouldBe true
    }

    "update should return null when user does not exist" {
        val user = User(code = "update-null-test", firstName = "Nobody", lastName = "Here", dayOfBirth = LocalDate.of(1990, 1, 1))

        val updated = repository.update(999L, user)

        updated shouldBe null
    }

    "delete should remove user when exists" {
        val user = User(code = "delete-test", firstName = "David", lastName = "Delete", dayOfBirth = LocalDate.of(1987, 9, 14))
        val created = repository.create(user)

        val deleted = repository.delete(created.id!!)

        deleted shouldBe true
        repository.findById(created.id!!) shouldBe null
    }

    "delete should return false when user does not exist" {
        val deleted = repository.delete(999L)

        deleted shouldBe false
    }

    "search should find users by firstName" {
        repository.create(User(code = "search-emma", firstName = "Emma", lastName = "Watson", dayOfBirth = LocalDate.of(1990, 4, 15)))
        repository.create(User(code = "search-emily", firstName = "Emily", lastName = "Stone", dayOfBirth = LocalDate.of(1988, 11, 6)))
        repository.create(User(code = "search-john", firstName = "John", lastName = "Doe", dayOfBirth = LocalDate.of(1985, 1, 20)))

        val results = repository.search(firstName = "Em")

        results shouldHaveSize 2
        results.map { it.firstName } shouldContainExactlyInAnyOrder listOf("Emma", "Emily")
    }

    "search should find users by lastName" {
        repository.create(User(code = "search-alice", firstName = "Alice", lastName = "Johnson", dayOfBirth = LocalDate.of(1992, 2, 28)))
        repository.create(User(code = "search-bob", firstName = "Bob", lastName = "Jones", dayOfBirth = LocalDate.of(1989, 8, 12)))
        repository.create(User(code = "search-charlie", firstName = "Charlie", lastName = "Smith", dayOfBirth = LocalDate.of(1991, 5, 9)))

        val results = repository.search(lastName = "Jo")

        results shouldHaveSize 2
        results.map { it.lastName } shouldContainExactlyInAnyOrder listOf("Johnson", "Jones")
    }

    "search should find users by both firstName and lastName" {
        repository.create(User(code = "search-mjordan", firstName = "Michael", lastName = "Jordan", dayOfBirth = LocalDate.of(1963, 2, 17)))
        repository.create(User(code = "search-mjackson", firstName = "Michael", lastName = "Jackson", dayOfBirth = LocalDate.of(1958, 8, 29)))
        repository.create(User(code = "search-mtyson", firstName = "Mike", lastName = "Tyson", dayOfBirth = LocalDate.of(1966, 6, 30)))

        val results = repository.search(firstName = "Michael", lastName = "J")

        results shouldHaveSize 2
        results.map { it.lastName } shouldContainExactlyInAnyOrder listOf("Jordan", "Jackson")
    }

    "search should return all users when no filters provided" {
        repository.create(User(code = "search-test1", firstName = "Test1", lastName = "User1", dayOfBirth = LocalDate.of(1990, 1, 1)))
        repository.create(User(code = "search-test2", firstName = "Test2", lastName = "User2", dayOfBirth = LocalDate.of(1991, 2, 2)))

        val results = repository.search()

        results shouldHaveSize 2
    }
})


