package com.example.projek_rafiraka.Catatan

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.projek_rafiraka.data.AppDatabase
import com.example.projek_rafiraka.data.entity.CatatanEntity
import com.example.projek_rafiraka.databinding.ActivityCatatanFormBinding
import kotlinx.coroutines.launch

class CatatanFormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCatatanFormBinding
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCatatanFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationIcon(android.R.drawable.ic_menu_revert)
        binding.toolbar.setNavigationOnClickListener { finish() }

        db = AppDatabase.getInstance(this)

        binding.btnSaveCatatan.setOnClickListener {
            val judul = binding.etJudulCatatan.text.toString().trim()
            val kategori = binding.etKategoriCatatan.text.toString().trim()
            val isi = binding.etIsiCatatan.text.toString().trim()

            if (judul.isBlank() || kategori.isBlank() || isi.isBlank()) {
                Toast.makeText(this, "Isi semua kolom!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.btnSaveCatatan.isEnabled = false
            lifecycleScope.launch {
                try {
                    db.catatanDao().insert(
                        CatatanEntity(
                            judul = judul,
                            kategori = kategori,
                            isi = isi
                        )
                    )
                    Toast.makeText(this@CatatanFormActivity, "Catatan tersimpan!", Toast.LENGTH_SHORT).show()
                    finish()
                } catch (e: Exception) {
                    binding.btnSaveCatatan.isEnabled = true
                    Toast.makeText(this@CatatanFormActivity, "Gagal menyimpan catatan", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}