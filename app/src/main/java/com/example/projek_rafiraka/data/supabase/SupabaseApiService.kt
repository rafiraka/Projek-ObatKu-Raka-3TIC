package com.example.projek_rafiraka.Supabase

import retrofit2.Response
import retrofit2.http.*

interface SupabaseApiService {

    // ==================== TABEL OBAT ====================
    @GET("obat?select=*&order=id.desc")
    suspend fun getAllObat(): Response<List<ObatSupabase>>

    @Headers("Prefer: return=representation")
    @POST("obat")
    suspend fun insertObat(@Body obat: ObatSupabase): Response<List<ObatSupabase>>

    @Headers("Prefer: return=representation")
    @PATCH("obat")
    suspend fun updateObat(
        @Query("id") idFilter: String,
        @Body obat: ObatSupabase
    ): Response<List<ObatSupabase>>

    @DELETE("obat")
    suspend fun deleteObat(@Query("id") idFilter: String): Response<Unit>

    // ==================== TABEL KONSULTASI ====================
    @GET("konsultasi?select=*&order=id.desc")
    suspend fun getAllKonsultasi(): Response<List<KonsultasiSupabase>>

    @Headers("Prefer: return=representation")
    @POST("konsultasi")
    suspend fun insertKonsultasi(@Body konsultasi: KonsultasiSupabase): Response<List<KonsultasiSupabase>>

    @Headers("Prefer: return=representation")
    @PATCH("konsultasi")
    suspend fun updateKonsultasi(
        @Query("id") idFilter: String,
        @Body konsultasi: KonsultasiSupabase
    ): Response<List<KonsultasiSupabase>>

    @DELETE("konsultasi")
    suspend fun deleteKonsultasi(@Query("id") idFilter: String): Response<Unit>
}