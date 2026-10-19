package com.example.projek_rafiraka

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.projek_rafiraka.Home.HomeFragment
import com.example.projek_rafiraka.Message.MessageFragment
import com.example.projek_rafiraka.More.MoreFragment
import com.example.projek_rafiraka.databinding.ActivityBaseBinding

class BaseActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBaseBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBaseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Atur padding system bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        // HomeFragment (Beranda) sebagai default
        replaceFragment(HomeFragment())

        // Listener klik Bottom Navigation
        binding.bottomNavView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> {
                    replaceFragment(HomeFragment())
                    true
                }
                R.id.navigation_tambah -> {
                    // Menampilkan MessageFragment (sebagai halaman Tambah Obat)
                    replaceFragment(MessageFragment())
                    true
                }
                R.id.navigation_riwayat -> {
                    // Menampilkan MoreFragment (sebagai halaman Riwayat)
                    replaceFragment(MoreFragment())
                    true
                }
                else -> false
            }
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(binding.fragmentContainer.id, fragment)
            .commit()
    }
}