package com.example.projek_rafiraka.Supabase

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.projek_rafiraka.databinding.ActivitySupabaseMenuBinding
import com.google.android.material.tabs.TabLayoutMediator

class SupabaseMenuActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySupabaseMenuBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySupabaseMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val tabTitles = listOf("Katalog Obat", "Konsultasi Apoteker")

        binding.viewPagerSupabase.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount(): Int = 2
            override fun createFragment(position: Int): Fragment {
                return if (position == 0) {
                    SupabaseListFragment.newInstance("OBAT")
                } else {
                    SupabaseListFragment.newInstance("KONSULTASI")
                }
            }
        }

        TabLayoutMediator(binding.tabLayoutSupabase, binding.viewPagerSupabase) { tab, position ->
            tab.text = tabTitles[position]
        }.attach()
    }
}