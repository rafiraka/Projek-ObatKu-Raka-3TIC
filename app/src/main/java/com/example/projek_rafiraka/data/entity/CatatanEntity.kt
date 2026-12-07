package com.example.projek_rafiraka.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "catatan_obat")
data class CatatanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val judul: String,
    val isi: String,
    val kategori: String,
    val createdAt: Long = System.currentTimeMillis()
)