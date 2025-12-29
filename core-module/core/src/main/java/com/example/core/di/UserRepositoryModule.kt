package com.example.core.di

import com.example.core.IUserRepository
import com.example.core.UserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface UserRepositoryModule {
    @Binds
    fun bindUserRepository(
        userRepository: UserRepository
    ): IUserRepository
}