package com.example.projek_rafiraka.Supabase

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projek_rafiraka.databinding.FragmentSupabaseListBinding
import kotlinx.coroutines.launch

class SupabaseListFragment : Fragment() {

    private var _binding: FragmentSupabaseListBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: SupabaseAdapter
    private var tabType: String = "OBAT"

    companion object {
        fun newInstance(type: String): SupabaseListFragment {
            val fragment = SupabaseListFragment()
            val args = Bundle()
            args.putString("TAB_TYPE", type)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tabType = arguments?.getString("TAB_TYPE") ?: "OBAT"
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSupabaseListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = SupabaseAdapter(
            mutableListOf(),
            onEditClick = { item -> bukaFormEdit(item) },
            onDeleteClick = { item -> konfirmasiHapus(item) }
        )

        binding.rvSupabaseList.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSupabaseList.adapter = adapter

        binding.fabTambahSupabase.setOnClickListener {
            val intent = if (tabType == "OBAT") {
                Intent(requireContext(), ObatFormActivity::class.java)
            } else {
                Intent(requireContext(), KonsultasiFormActivity::class.java)
            }
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        muatDataSupabase()
    }

    private fun muatDataSupabase() {
        binding.progressBarSupabase.visibility = View.VISIBLE
        binding.tvEmptySupabase.visibility = View.GONE

        lifecycleScope.launch {
            try {
                if (tabType == "OBAT") {
                    val response = SupabaseClient.api.getAllObat()
                    if (response.isSuccessful) {
                        val list = response.body() ?: emptyList()
                        val displayList = list.map {
                            SupabaseDisplayItem(
                                id = it.id ?: 0,
                                badge = it.kategori,
                                judul = it.namaObat,
                                deskripsi = "${it.dosis} • ${it.keterangan}",
                                rawObat = it
                            )
                        }
                        adapter.updateData(displayList)
                        binding.tvEmptySupabase.visibility =
                            if (displayList.isEmpty()) View.VISIBLE else View.GONE
                    } else {
                        Toast.makeText(requireContext(), "Gagal memuat Obat (${response.code()})", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    val response = SupabaseClient.api.getAllKonsultasi()
                    if (response.isSuccessful) {
                        val list = response.body() ?: emptyList()
                        val displayList = list.map {
                            SupabaseDisplayItem(
                                id = it.id ?: 0,
                                badge = "Pasien: ${it.namaPasien}",
                                judul = it.keluhan,
                                deskripsi = "Status/Jawaban: ${it.jawaban}",
                                rawKonsultasi = it
                            )
                        }
                        adapter.updateData(displayList)
                        binding.tvEmptySupabase.visibility =
                            if (displayList.isEmpty()) View.VISIBLE else View.GONE
                    } else {
                        Toast.makeText(requireContext(), "Gagal memuat Konsultasi (${response.code()})", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error koneksi: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBarSupabase.visibility = View.GONE
            }
        }
    }

    private fun bukaFormEdit(item: SupabaseDisplayItem) {
        if (tabType == "OBAT" && item.rawObat != null) {
            val intent = Intent(requireContext(), ObatFormActivity::class.java).apply {
                putExtra("ID", item.rawObat.id)
                putExtra("NAMA", item.rawObat.namaObat)
                putExtra("KATEGORI", item.rawObat.kategori)
                putExtra("DOSIS", item.rawObat.dosis)
                putExtra("KETERANGAN", item.rawObat.keterangan)
            }
            startActivity(intent)
        } else if (tabType == "KONSULTASI" && item.rawKonsultasi != null) {
            val intent = Intent(requireContext(), KonsultasiFormActivity::class.java).apply {
                putExtra("ID", item.rawKonsultasi.id)
                putExtra("NAMA_PASIEN", item.rawKonsultasi.namaPasien)
                putExtra("KELUHAN", item.rawKonsultasi.keluhan)
                putExtra("JAWABAN", item.rawKonsultasi.jawaban)
            }
            startActivity(intent)
        }
    }

    private fun konfirmasiHapus(item: SupabaseDisplayItem) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Data Supabase")
            .setMessage("Yakin ingin menghapus '${item.judul}' dari server?")
            .setPositiveButton("Ya") { _, _ ->
                lifecycleScope.launch {
                    try {
                        val response = if (tabType == "OBAT") {
                            SupabaseClient.api.deleteObat("eq.${item.id}")
                        } else {
                            SupabaseClient.api.deleteKonsultasi("eq.${item.id}")
                        }
                        if (response.isSuccessful) {
                            Toast.makeText(requireContext(), "Data berhasil dihapus!", Toast.LENGTH_SHORT).show()
                            muatDataSupabase()
                        } else {
                            Toast.makeText(requireContext(), "Gagal menghapus (${response.code()})", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}