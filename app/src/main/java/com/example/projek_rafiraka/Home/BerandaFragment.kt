package com.example.projek_rafiraka.Home

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.projek_rafiraka.Catatan.CatatanObatActivity
import com.example.projek_rafiraka.EksplorActivity
import com.example.projek_rafiraka.LoginActivity
import com.example.projek_rafiraka.MainActivity
import com.example.projek_rafiraka.R
import com.example.projek_rafiraka.Supabase.SupabaseClient
import com.example.projek_rafiraka.Supabase.SupabaseMenuActivity
import com.example.projek_rafiraka.data.AppDatabase
import com.example.projek_rafiraka.databinding.FragmentBerandaBinding
import com.example.projek_rafiraka.notification.AlarmHelper
import com.google.android.material.chip.Chip
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BerandaFragment : Fragment() {

    private var _binding: FragmentBerandaBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBerandaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val username = sharedPref.getString("username", "Pengguna")
        binding.tvWelcome.text = "Selamat Datang, $username!"

        binding.btnDetailActivity.setOnClickListener {
            val intent = Intent(requireContext(), EksplorActivity::class.java)
            startActivity(intent)
        }

        binding.btnLogout.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Konfirmasi Logout")
                .setMessage("Apakah Anda yakin ingin keluar dari aplikasi?")
                .setPositiveButton("Ya") { dialog, _ ->
                    sharedPref.edit().putBoolean("is_logged_in", false).apply()
                    val intent = Intent(requireContext(), LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    dialog.dismiss()
                }
                .setNegativeButton("Batal") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        }

        binding.chipGroupFilter.setOnCheckedStateChangeListener { group, checkedIds ->
            val selectedChipId = checkedIds.firstOrNull()
            val filterText = if (selectedChipId != null) {
                group.findViewById<Chip>(selectedChipId).text.toString()
            } else {
                "Semua"
            }
            Toast.makeText(requireContext(), "Filter: $filterText", Toast.LENGTH_SHORT).show()
            muatDaftarObat(filterText)
        }

        val gridButtons = listOf(
            binding.btnSemuaObat to "Kategori: Semua Obat",
            binding.btnObatKeras to "Kategori: Keras",
            binding.btnVitamin to "Kategori: Vitamin",
            binding.btnSuplemen to "Kategori: Suplemen"
        )

        for ((button, message) in gridButtons) {
            button.setOnClickListener {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnResep.setOnClickListener {
            val intent = Intent(requireContext(), SupabaseMenuActivity::class.java)
            startActivity(intent)
        }

        binding.btnDll.setOnClickListener {
            val intent = Intent(requireContext(), CatatanObatActivity::class.java)
            startActivity(intent)
        }

        muatDaftarObat("Semua")
    }

    private fun muatDaftarObat(filterAnjuran: String = "Semua") {
        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val obatJsonStr = sharedPref.getString("daftar_obat_json", "[]")
        val jsonArray = JSONArray(obatJsonStr)

        binding.containerObatList.removeAllViews()

        var countTampil = 0

        for (i in 0 until jsonArray.length()) {
            val item = jsonArray.getJSONObject(i)
            val nama = item.getString("nama")
            val dosis = item.getString("dosis")
            val waktu = item.getString("waktu")
            val anjuran = item.optString("anjuran", "Sesudah Makan")
            val imageUriStr = item.optString("imageUri", "")
            val supabaseId = item.optInt("supabaseId", -1)

            if (filterAnjuran != "Semua" && filterAnjuran != anjuran) {
                continue
            }
            countTampil++

            val cardView = layoutInflater.inflate(R.layout.item_obat, binding.containerObatList, false)
            val tvNama = cardView.findViewById<TextView>(R.id.tvNamaObatCard)
            val tvDetail = cardView.findViewById<TextView>(R.id.tvDetailObatCard)
            val imgObat = cardView.findViewById<ImageView>(R.id.imgObatCard)
            val cbSudah = cardView.findViewById<CheckBox>(R.id.cbSudahMinum)
            val btnHapus = cardView.findViewById<TextView>(R.id.btnHapusObat)

            tvNama.text = nama
            tvDetail.text = "$waktu • $dosis ($anjuran)"

            if (imageUriStr.isNotEmpty()) {
                try {
                    imgObat.setImageURI(Uri.parse(imageUriStr))
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            cardView.setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("Kelola Obat '$nama'")
                    .setMessage("Apakah Anda ingin mengedit jadwal obat ini?")
                    .setPositiveButton("Edit Obat") { _, _ ->
                        sharedPref.edit().putInt("edit_obat_index", i).apply()
                        val mainActivity = activity as? MainActivity
                        mainActivity?.navigateToTab(R.id.nav_tambah_obat)
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }

            cbSudah.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    val currentTime = SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault()).format(Date())
                    simpanKeRiwayat(nama, "$dosis ($anjuran)", currentTime, imageUriStr)
                    Toast.makeText(requireContext(), "Obat '$nama' telah diminum!", Toast.LENGTH_SHORT).show()
                }
            }

            btnHapus.setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("Hapus Obat")
                    .setMessage("Hapus jadwal obat '$nama' dari penyimpanan lokal & cloud Supabase?")
                    .setPositiveButton("Ya") { dialog, _ ->
                        hapusObatDariPrefDanSupabase(i, nama, waktu, supabaseId, filterAnjuran)
                        dialog.dismiss()
                    }
                    .setNegativeButton("Batal") { dialog, _ ->
                        dialog.dismiss()
                    }
                    .show()
            }

            binding.containerObatList.addView(cardView)
        }

        if (countTampil == 0) {
            val tvEmpty = TextView(requireContext()).apply {
                text = if (filterAnjuran == "Semua") {
                    "Belum ada jadwal obat yang ditambahkan."
                } else {
                    "Tidak ada obat untuk filter '$filterAnjuran'."
                }
                textSize = 14f
                setPadding(0, 16, 0, 16)
            }
            binding.containerObatList.addView(tvEmpty)
        }
    }

    private fun hapusObatDariPrefDanSupabase(
        index: Int,
        namaObat: String,
        waktuObat: String,
        supabaseId: Int,
        filterAnjuran: String
    ) {
        val appContext = requireContext().applicationContext

        // 0. Batalkan alarm notifikasi pengingat untuk obat ini
        AlarmHelper.batalkanSemuaJam(appContext, namaObat, waktuObat)

        // 1. Hapus dari SharedPreferences Lokal
        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val existingJson = sharedPref.getString("daftar_obat_json", "[]")
        val jsonArray = JSONArray(existingJson)

        val newJsonArray = JSONArray()
        for (i in 0 until jsonArray.length()) {
            if (i != index) {
                newJsonArray.put(jsonArray.getJSONObject(i))
            }
        }
        sharedPref.edit().putString("daftar_obat_json", newJsonArray.toString()).apply()
        muatDaftarObat(filterAnjuran)

        // 2. Hapus dari Room Database Lokal (SQLite) & Server Cloud Supabase
        viewLifecycleOwner.lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                try {
                    val db = AppDatabase.getInstance(appContext)
                    db.catatanDao().deleteByNamaObat(namaObat)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            try {
                if (supabaseId != -1) {
                    val response = SupabaseClient.api.deleteObat("eq.$supabaseId")
                    if (isAdded) {
                        if (response.isSuccessful) {
                            Toast.makeText(requireContext(), "Obat '$namaObat' dihapus dari Lokal & Supabase!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(requireContext(), "Dihapus dari Lokal (Cloud: ${response.code()})", Toast.LENGTH_SHORT).show()
                        }
                    }
                } else if (isAdded) {
                    Toast.makeText(requireContext(), "Obat '$namaObat' dihapus dari Lokal!", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                if (isAdded) {
                    Toast.makeText(requireContext(), "Obat '$namaObat' dihapus dari Lokal (Offline)", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun simpanKeRiwayat(nama: String, dosis: String, waktuRealtime: String, imageUri: String) {
        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val existingRiwayat = sharedPref.getString("riwayat_obat_json", "[]")
        val jsonArray = JSONArray(existingRiwayat)

        val newObject = JSONObject().apply {
            put("nama", nama)
            put("dosis", dosis)
            put("waktuRealtime", waktuRealtime)
            put("imageUri", imageUri)
        }
        jsonArray.put(newObject)

        sharedPref.edit().putString("riwayat_obat_json", jsonArray.toString()).apply()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}