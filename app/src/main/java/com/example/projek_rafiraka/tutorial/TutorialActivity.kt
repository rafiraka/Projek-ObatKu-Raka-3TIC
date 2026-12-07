package com.example.projek_rafiraka.tutorial

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.projek_rafiraka.LoginActivity
import com.example.projek_rafiraka.MainActivity
import com.example.projek_rafiraka.databinding.ActivityTutorialBinding

class TutorialActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTutorialBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTutorialBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val fragmentsList = listOf(
            Tutorial1Fragment(),
            Tutorial2Fragment(),
            Tutorial3Fragment()
        )

        val adapter = TutorialFragmentAdapter(this, fragmentsList)
        binding.viewPagerTutorial.adapter = adapter

        // Hubungkan DotsIndicator dengan ViewPager2
        binding.dotsIndicator.attachTo(binding.viewPagerTutorial)

        binding.btnMulai.setOnClickListener {
            // Simpan status bahwa tutorial sudah dilihat
            val sharedPref = getSharedPreferences("user_pref", Context.MODE_PRIVATE)
            sharedPref.edit().putBoolean("tutorial_seen", true).apply()

            // Lanjut ke LoginActivity atau MainActivity sesuai status login
            val isLoggedIn = sharedPref.getBoolean("is_logged_in", false)
            val nextIntent = if (isLoggedIn) {
                Intent(this, MainActivity::class.java)
            } else {
                Intent(this, LoginActivity::class.java)
            }
            startActivity(nextIntent)
            finish()
        }
    }
}