package com.example.projek_rafiraka.More

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SimpleAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.projek_rafiraka.databinding.FragmentMoreBinding

class MoreFragment : Fragment() {

    private var _binding: FragmentMoreBinding? = null
    private val binding get() = _binding!!

    // Data Informasi & Panduan ObatKu (SimpleAdapter)
    private val dataListWithDesc = listOf(
        mapOf(
            "title" to "Aturan Minum Obat",
            "desc" to "Panduan minum obat sebelum atau sesudah makan"
        ),
        mapOf(
            "title" to "Penyimpanan Obat",
            "desc" to "Cara menyimpan obat agar kualitasnya tetap terjaga"
        ),
        mapOf(
            "title" to "Efek Samping Umum",
            "desc" to "Informasi gejala efek samping obat yang sering terjadi"
        ),
        mapOf(
            "title" to "Kategori Obat Bebas",
            "desc" to "Daftar obat yang dapat dibeli tanpa resep dokter"
        ),
        mapOf(
            "title" to "Layanan Pengingat",
            "desc" to "Pengaturan jadwal alarm minum obat otomatis"
        ),
        mapOf(
            "title" to "Pusat Bantuan & Kebijakan",
            "desc" to "Syarat, ketentuan, dan panduan penggunaan ObatKu"
        )
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoreBinding.inflate(
            inflater,
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Set Toolbar Title
        (requireActivity() as AppCompatActivity)
            .setSupportActionBar(binding.toolbar)

        (requireActivity() as AppCompatActivity)
            .supportActionBar?.title = "More"

        // Adapter SimpleAdapter untuk judul & deskripsi
        val adapter = SimpleAdapter(
            requireContext(),
            dataListWithDesc,
            android.R.layout.simple_list_item_2,
            arrayOf("title", "desc"),
            intArrayOf(
                android.R.id.text1,
                android.R.id.text2
            )
        )

        // Hubungkan adapter dengan ListView di layout kamu
        binding.listViewItems.adapter = adapter

        // Aksi saat item diklik
        binding.listViewItems.setOnItemClickListener { _, _, position, _ ->
            val selectedItem = dataListWithDesc[position]
            val title = selectedItem["title"]
            val desc = selectedItem["desc"]

            Toast.makeText(
                requireContext(),
                "Kamu memilih: $title ($desc)",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}