package com.example.ternakku.data.remote

import com.example.ternakku.data.local.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiConfig {

    /**
     * Gunakan 10.0.2.2 untuk mengakses localhost komputer dari Android Emulator.
     * Jika menjalankan di HP fisik (1 jaringan WiFi), ganti dengan IP lokal laptop (misal: http://192.168.1.10:3000/api/v1/).
     */
    const val BASE_URL = "http://10.0.2.2:3000/api/v1/"

    fun createApiService(tokenManager: TokenManager): ApiService {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        // Interceptor untuk menyisipkan JWT token (Authorization Layer) secara otomatis
        val authInterceptor = Interceptor { chain ->
            val token = runBlocking { tokenManager.getToken() }
            val originalRequest = chain.request()
            val requestBuilder = originalRequest.newBuilder()

            if (!token.isNullOrBlank()) {
                requestBuilder.addHeader("Authorization", "Bearer $token")
            }

            chain.proceed(requestBuilder.build())
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
