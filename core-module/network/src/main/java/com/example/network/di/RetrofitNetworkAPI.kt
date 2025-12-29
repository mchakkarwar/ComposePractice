package com.example.network.di

import dagger.Lazy
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.Call
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import javax.inject.Inject
import javax.inject.Singleton

private interface RetrofitNetworkAPI {
    // Define your Retrofit API endpoints here
    // For example:
    @GET("users/{id}")
    suspend fun getUser(@Path("id") userId: String): NetworkResponse<String>
}

@Serializable
private data class NetworkResponse<T>(
    val data: T,
)

/**
 * Retrofit backed Network API
 */

@Singleton
class RetrofitNetworkClient @Inject constructor(
    json: Json,
    okhttpCallFactory: Lazy<Call.Factory>
) : NetworkDataSource {

    private val networkAPI = Retrofit.Builder().baseUrl("https://www.google.com")
        .callFactory { okhttpCallFactory.get().newCall(it) }
        .addConverterFactory(
            json.asConverterFactory("application/json".toMediaType()),
        )
        .build()
        .create(RetrofitNetworkAPI::class.java);

    override suspend fun getUserData(userId: String): String =
        networkAPI.getUser(userId).data

}