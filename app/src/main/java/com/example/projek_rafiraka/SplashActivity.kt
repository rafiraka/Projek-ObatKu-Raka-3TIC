package com.example.projek_rafiraka

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.projek_rafiraka.tutorial.TutorialActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        Handler(Looper.getMainLooper()).postDelayed({
            // Selalu buka TutorialActivity terlebih dahulu setelah Splash Screen
            val intent = Intent(this, TutorialActivity::class.java)
            startActivity(intent)
            finish()
        }, 2000)
    }
}