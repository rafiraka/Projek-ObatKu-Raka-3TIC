package com.example.projek_rafiraka.Supabase

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object SupabaseClient {

    private const val BASE_URL = "https://uptgblovmiblhrxszocz.supabase.co/rest/v1/"
    private const val API_KEY = "sb_publishable_UgWsUha-4Lu86auIJNsAYA_5WUoZ347"

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val requestBuilder = chain.request().newBuilder()
                .addHeader("apikey", API_KEY)
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=representation")

            // Hanya tambahkan header Authorization Bearer jika menggunakan kunci JWT klasik (eyJ...)
            if (API_KEY.startsWith("eyJ")) {
                requestBuilder.addHeader("Authorization", "Bearer $API_KEY")
            }

            chain.proceed(requestBuilder.build())
        }
        .build()

    val api: SupabaseApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SupabaseApiService::class.java)
    }
}