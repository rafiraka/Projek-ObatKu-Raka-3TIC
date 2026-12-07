package com.example.projek_rafiraka.data.model

import com.google.gson.annotations.SerializedName

data class ObatOnline(
    val id: Long = 0,
    @SerializedName("nama_obat")
    val namaObat: String,
    val kategori: String,
    val dosis: String,
    val harga: Int
)