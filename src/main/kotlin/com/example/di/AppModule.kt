package com.example.di

import com.example.repositories.RoleRepository
import com.example.repositories.RoleRepositoryImpl
import com.example.repositories.UserRepository
import com.example.repositories.UserRepositoryImpl
import com.example.services.AuthorizationService
import com.example.services.AuthorizationServiceImpl
import com.example.services.UserService
import com.example.services.UserServiceImpl
import org.koin.dsl.module

/**
 * Koin dependency injection modules.
 */
val appModule = module {
    // Repository layer
    single<UserRepository> { UserRepositoryImpl() }
    single<RoleRepository> { RoleRepositoryImpl() }

    // Service layer
    single<UserService> { UserServiceImpl(get()) }
    single<AuthorizationService> { AuthorizationServiceImpl(get()) }
}
