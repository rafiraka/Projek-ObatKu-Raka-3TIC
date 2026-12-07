package com.example.projek_rafiraka

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class ObatKuTabsAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {
    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> TabEdukasiFragment()
            1 -> TabKatalogFragment()
            2 -> TabKontakFragment()
            else -> throw IllegalStateException("Posisi tidak valid")
        }
    }
}