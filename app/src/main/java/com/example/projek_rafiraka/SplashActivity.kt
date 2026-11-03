package com.example.projek_rafiraka

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.projek_rafiraka.databinding.ActivitySplashBinding

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Jeda 2 detik lalu cek status login dari SharedPreferences
        Handler(Looper.getMainLooper()).postDelayed({
            val sharedPref = getSharedPreferences("user_pref", Context.MODE_PRIVATE)
            val isLoggedIn = sharedPref.getBoolean("isLoggedIn", false)

            // Menggunakan ekspresi 'if' ringkas sesuai modul Pertemuan 7
            val targetClass = if (isLoggedIn) MainActivity::class.java else LoginActivity::class.java
            val intent = Intent(this, targetClass)

            if (isLoggedIn) {
                val username = sharedPref.getString("username", "")
                intent.putExtra("nama", username)
            }

            startActivity(intent)
            finish() // Tutup SplashActivity agar tidak bisa di-back
        }, 2000)
    }
}