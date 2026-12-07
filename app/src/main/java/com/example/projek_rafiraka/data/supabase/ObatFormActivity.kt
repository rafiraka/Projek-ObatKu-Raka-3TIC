package com.example.projek_rafiraka.Supabase

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.projek_rafiraka.databinding.ActivityObatFormBinding
import kotlinx.coroutines.launch

class ObatFormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityObatFormBinding
    private var editId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityObatFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        editId = intent.getIntExtra("ID", -1)
        if (editId != -1) {
            binding.tvHeaderObatForm.text = "Edit Data Obat (Supabase)"
            binding.btnSimpanObatSupa.text = "Update Data Obat"
            binding.etNamaObatSupa.setText(intent.getStringExtra("NAMA"))
            binding.etKategoriObatSupa.setText(intent.getStringExtra("KATEGORI"))
            binding.etDosisObatSupa.setText(intent.getStringExtra("DOSIS"))
            binding.etKeteranganObatSupa.setText(intent.getStringExtra("KETERANGAN"))
        }

        binding.btnSimpanObatSupa.setOnClickListener {
            val nama = binding.etNamaObatSupa.text.toString().trim()
            val kategori = binding.etKategoriObatSupa.text.toString().trim()
            val dosis = binding.etDosisObatSupa.text.toString().trim()
            val keterangan = binding.etKeteranganObatSupa.text.toString().trim()

            if (nama.isEmpty() || kategori.isEmpty() || dosis.isEmpty()) {
                Toast.makeText(this, "Nama, kategori, dan dosis wajib diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val dataObat = ObatSupabase(
                namaObat = nama,
                kategori = kategori,
                dosis = dosis,
                keterangan = keterangan
            )

            lifecycleScope.launch {
                try {
                    val response = if (editId == -1) {
                        SupabaseClient.api.insertObat(dataObat)
                    } else {
                        SupabaseClient.api.updateObat("eq.$editId", dataObat)
                    }

                    if (response.isSuccessful) {
                        Toast.makeText(this@ObatFormActivity, "Berhasil disimpan ke Supabase!", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this@ObatFormActivity, "Gagal menyimpan (${response.code()})", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@ObatFormActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}