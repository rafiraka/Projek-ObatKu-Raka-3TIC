package com.example.projek_rafiraka.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.projek_rafiraka.data.entity.CatatanEntity

@Dao
interface CatatanDao {
    @Query("SELECT * FROM catatan_obat ORDER BY createdAt DESC")
    suspend fun getAll(): List<CatatanEntity>

    @Insert
    suspend fun insert(catatan: CatatanEntity)

    @Delete
    suspend fun delete(catatan: CatatanEntity)

    @Query("DELETE FROM catatan_obat WHERE judul LIKE :namaObat || '%'")
    suspend fun deleteByNamaObat(namaObat: String)
}