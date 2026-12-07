package com.example.projek_rafiraka

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.projek_rafiraka.databinding.ActivityEksplorBinding
import com.google.android.material.tabs.TabLayoutMediator

class EksplorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEksplorBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEksplorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Katalog & Informasi Obat"
        binding.toolbar.setNavigationIcon(android.R.drawable.ic_menu_revert)
        binding.toolbar.setNavigationOnClickListener { finish() }

        val tabsAdapter = ObatKuTabsAdapter(this)
        binding.viewPager.adapter = tabsAdapter

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            when (position) {
                0 -> {
                    tab.text = "Edukasi"
                    tab.icon = ContextCompat.getDrawable(this, android.R.drawable.ic_dialog_info)
                }
                1 -> {
                    tab.text = "Katalog"
                    tab.icon = ContextCompat.getDrawable(this, android.R.drawable.ic_menu_search)
                    val badge = tab.getOrCreateBadge()
                    badge.isVisible = true
                    badge.number = 50
                }
                2 -> {
                    tab.text = "Kontak"
                    tab.icon = ContextCompat.getDrawable(this, android.R.drawable.ic_menu_call)
                }
            }
        }.attach()
    }
}