package com.example.projek_rafiraka.data.api

import com.example.projek_rafiraka.data.model.KonsultasiNote
import com.example.projek_rafiraka.data.model.ObatOnline
import retrofit2.Response
import retrofit2.http.*

interface SupabaseApiService {

    // ================= TABEL 1: obat_online =================
    @Headers("Accept-Profile: mobile")
    @GET("obat_online")
    suspend fun getObatOnline(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.desc"
    ): List<ObatOnline>

    @Headers("Content-Profile: mobile")
    @POST("obat_online")
    suspend fun addObatOnline(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @PATCH("obat_online")
    suspend fun editObatOnline(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @DELETE("obat_online")
    suspend fun deleteObatOnline(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String
    ): Response<Unit>

    // ================= TABEL 2: konsultasi_note =================
    @Headers("Accept-Profile: mobile")
    @GET("konsultasi_note")
    suspend fun getKonsultasiNotes(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.desc"
    ): List<KonsultasiNote>

    @Headers("Content-Profile: mobile")
    @POST("konsultasi_note")
    suspend fun addKonsultasiNote(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @PATCH("konsultasi_note")
    suspend fun editKonsultasiNote(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @DELETE("konsultasi_note")
    suspend fun deleteKonsultasiNote(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String
    ): Response<Unit>
}