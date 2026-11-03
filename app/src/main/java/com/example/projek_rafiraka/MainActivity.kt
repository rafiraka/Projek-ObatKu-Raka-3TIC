package com.example.projek_rafiraka

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.projek_rafiraka.databinding.ActivityMainBinding
import com.example.projek_rafiraka.Home.BerandaFragment
import com.example.projek_rafiraka.Message.TambahObatFragment
import com.example.projek_rafiraka.More.RiwayatFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Halaman awal saat aplikasi dibuka
        loadFragment(BerandaFragment())

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_beranda -> loadFragment(BerandaFragment())
                R.id.nav_tambah_obat -> loadFragment(TambahObatFragment())
                R.id.nav_riwayat -> loadFragment(RiwayatFragment())
            }
            true
        }
    }

    fun navigateToTab(itemId: Int) {
        binding.bottomNavigation.selectedItemId = itemId
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}