package com.example.di

import com.example.repositories.UserRepository
import com.example.repositories.UserRepositoryImpl
import com.example.services.UserService
import com.example.services.UserServiceImpl
import org.koin.dsl.module

/**
 * Koin dependency injection modules.
 */
val appModule = module {
    // Repository layer
    single<UserRepository> { UserRepositoryImpl() }

    // Service layer
    single<UserService> { UserServiceImpl(get()) }
}
