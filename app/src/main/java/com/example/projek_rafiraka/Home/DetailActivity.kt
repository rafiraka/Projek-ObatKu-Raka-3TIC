package com.example.projek_rafiraka.Home

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.projek_rafiraka.databinding.ActivityDetailBinding

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Konfigurasi Toolbar Kustom agar menampilkan judul & subtitle yang sesuai
        setSupportActionBar(binding.toolbarDetail)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            title = "Informasi Aplikasi"
            subtitle = "Panduan & Ketentuan Penggunaan ObatKu"
        }

        // Aksi klik tombol panah kembali pada Toolbar
        binding.toolbarDetail.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // Aksi klik tombol btnOpenJurnal untuk membuka link jurnal BPOM di browser
        binding.btnOpenJurnal.setOnClickListener {
            val jurnalUrl = "https://perpustakaan.pom.go.id/ekatalog_filter/Jurnal"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(jurnalUrl))
            startActivity(intent)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}