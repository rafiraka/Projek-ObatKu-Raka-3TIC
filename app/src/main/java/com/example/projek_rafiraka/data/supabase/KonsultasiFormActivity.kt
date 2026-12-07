package com.example.projek_rafiraka.Supabase

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.projek_rafiraka.databinding.ActivityKonsultasiFormBinding
import kotlinx.coroutines.launch

class KonsultasiFormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKonsultasiFormBinding
    private var editId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityKonsultasiFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        editId = intent.getIntExtra("ID", -1)
        if (editId != -1) {
            binding.tvHeaderKonsultasiForm.text = "Edit Konsultasi (Supabase)"
            binding.btnSimpanKonsultasiSupa.text = "Update Konsultasi"
            binding.etNamaPasienSupa.setText(intent.getStringExtra("NAMA_PASIEN"))
            binding.etKeluhanSupa.setText(intent.getStringExtra("KELUHAN"))
            binding.etJawabanSupa.setText(intent.getStringExtra("JAWABAN"))
        }

        binding.btnSimpanKonsultasiSupa.setOnClickListener {
            val namaPasien = binding.etNamaPasienSupa.text.toString().trim()
            val keluhan = binding.etKeluhanSupa.text.toString().trim()
            val jawabanInput = binding.etJawabanSupa.text.toString().trim()
            val jawaban = if (jawabanInput.isEmpty()) "Menunggu balasan apoteker" else jawabanInput

            if (namaPasien.isEmpty() || keluhan.isEmpty()) {
                Toast.makeText(this, "Nama pasien dan keluhan wajib diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val dataKonsultasi = KonsultasiSupabase(
                namaPasien = namaPasien,
                keluhan = keluhan,
                jawaban = jawaban
            )

            lifecycleScope.launch {
                try {
                    val response = if (editId == -1) {
                        SupabaseClient.api.insertKonsultasi(dataKonsultasi)
                    } else {
                        SupabaseClient.api.updateKonsultasi("eq.$editId", dataKonsultasi)
                    }

                    if (response.isSuccessful) {
                        Toast.makeText(this@KonsultasiFormActivity, "Konsultasi tersimpan ke Supabase!", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this@KonsultasiFormActivity, "Gagal menyimpan (${response.code()})", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@KonsultasiFormActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}