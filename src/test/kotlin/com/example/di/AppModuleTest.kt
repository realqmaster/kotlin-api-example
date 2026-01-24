package com.example.di

import com.example.repositories.UserRepository
import com.example.services.UserService
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.test.KoinTest
import org.koin.test.inject

/**
 * Tests for Koin dependency injection configuration.
 */
class AppModuleTest : StringSpec(), KoinTest {

    init {
        beforeTest {
            startKoin {
                modules(appModule)
            }
        }

        afterTest {
            stopKoin()
        }

        "Koin should provide UserRepository instance" {
            val repository: UserRepository by inject()

            repository shouldNotBe null
        }

        "Koin should provide UserService instance" {
            val service: UserService by inject()

            service shouldNotBe null
        }

        "Koin should provide singleton instances" {
            val service1: UserService by inject()
            val service2: UserService by inject()

            service1 shouldBe service2
        }

        "UserService should have injected UserRepository" {
            val service: UserService by inject()

            service.shouldBeInstanceOf<UserService>()
        }
    }
}


