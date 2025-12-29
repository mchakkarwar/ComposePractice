package com.example.network.di

interface NetworkDataSource {
    suspend fun getUserData(userId: String): String
}