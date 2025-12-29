package com.example.core

import com.example.network.di.NetworkDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class UserRepository @Inject constructor(private val networkDataSource: NetworkDataSource) : IUserRepository {
    override fun fetchUserData(userId: String): Flow<String> {

        return flow {
            networkDataSource.getUserData("abc")
            emit("User data for $userId")
        }.flowOn(Dispatchers.IO)
    }
}