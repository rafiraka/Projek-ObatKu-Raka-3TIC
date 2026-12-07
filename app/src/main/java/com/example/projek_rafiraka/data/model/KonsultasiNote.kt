package com.example.projek_rafiraka.data.model

import com.google.gson.annotations.SerializedName

data class KonsultasiNote(
    val id: Long = 0,
    val judul: String,
    val isi: String,
    @SerializedName("nama_pasien")
    val namaPasien: String,
    @SerializedName("create_at")
    val createAt: String? = null
)