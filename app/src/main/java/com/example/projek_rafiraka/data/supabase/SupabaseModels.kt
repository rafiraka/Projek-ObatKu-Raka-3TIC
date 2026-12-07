package com.example.projek_rafiraka.Supabase

import com.google.gson.annotations.SerializedName

data class ObatSupabase(
    val id: Int? = null,
    @SerializedName("nama_obat") val namaObat: String,
    val kategori: String,
    val dosis: String,
    val keterangan: String
)

data class KonsultasiSupabase(
    val id: Int? = null,
    @SerializedName("nama_pasien") val namaPasien: String,
    val keluhan: String,
    val jawaban: String = "Menunggu balasan apoteker"
)