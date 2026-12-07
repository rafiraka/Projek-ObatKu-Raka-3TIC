package com.example.projek_rafiraka.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    const val BASE_URL = "https://GANTI_PROJECT_REF.supabase.co/rest/v1/"
    const val API_KEY = "sb_publishable_GANTI_DENGAN_KEY"

    val service: SupabaseApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SupabaseApiService::class.java)
    }
}