package com.example.ternakku.data

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    // Emulator Android Studio -> http://10.0.2.2:3000/api/v1/
    // HP Fisik -> ganti dengan IP LAN PC, misal: http://192.168.1.10:3000/api/v1/
    const val BASE_URL = "http://10.69.3.110:3000/api/v1/"

    fun create(tokenManager: TokenManager): TernakApiService {
        val authInterceptor = Interceptor { chain ->
            val token = runBlocking { tokenManager.tokenFlow.first() }
            val builder = chain.request().newBuilder()
            if (!token.isNullOrBlank()) {
                builder.addHeader("Authorization", "Bearer $token")
            }
            chain.proceed(builder.build())
        }

        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TernakApiService::class.java)
    }
}
