package com.example.core

import kotlinx.coroutines.flow.Flow

interface IUserRepository {
    fun fetchUserData(userId: String): Flow<String>
}