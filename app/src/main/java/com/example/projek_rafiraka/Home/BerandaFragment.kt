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
// Import LoginActivity dan R dari package utama projek
import com.example.projek_rafiraka.LoginActivity
import com.example.projek_rafiraka.R
import com.example.projek_rafiraka.databinding.FragmentBerandaBinding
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

        // Event Klik Tombol Detail Activity (DetailActivity berada dalam package yang sama: com.example.projek_rafiraka.Home)
        binding.btnDetailActivity.setOnClickListener {
            val intent = Intent(requireContext(), DetailActivity::class.java)
            startActivity(intent)
        }

        // Event Klik Tombol Logout dengan Konfirmasi Dialog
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

        muatDaftarObat()
    }

    private fun muatDaftarObat() {
        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val obatJsonStr = sharedPref.getString("daftar_obat_json", "[]")
        val jsonArray = JSONArray(obatJsonStr)

        binding.containerObatList.removeAllViews()

        if (jsonArray.length() == 0) {
            val tvEmpty = TextView(requireContext()).apply {
                text = "Belum ada jadwal obat yang ditambahkan."
                textSize = 14f
                setPadding(0, 16, 0, 16)
            }
            binding.containerObatList.addView(tvEmpty)
        } else {
            for (i in 0 until jsonArray.length()) {
                val item = jsonArray.getJSONObject(i)
                val nama = item.getString("nama")
                val dosis = item.getString("dosis")
                val waktu = item.getString("waktu")
                val imageUriStr = item.optString("imageUri", "")

                val cardView = layoutInflater.inflate(R.layout.item_obat, binding.containerObatList, false)
                val tvNama = cardView.findViewById<TextView>(R.id.tvNamaObatCard)
                val tvDetail = cardView.findViewById<TextView>(R.id.tvDetailObatCard)
                val imgObat = cardView.findViewById<ImageView>(R.id.imgObatCard)
                val cbSudah = cardView.findViewById<CheckBox>(R.id.cbSudahMinum)
                val btnHapus = cardView.findViewById<TextView>(R.id.btnHapusObat)

                tvNama.text = nama
                tvDetail.text = "$waktu • $dosis"

                if (imageUriStr.isNotEmpty()) {
                    try {
                        imgObat.setImageURI(Uri.parse(imageUriStr))
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                cbSudah.setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        val currentTime = SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault()).format(Date())
                        simpanKeRiwayat(nama, dosis, currentTime, imageUriStr)
                        Toast.makeText(requireContext(), "Obat '$nama' telah diminum!", Toast.LENGTH_SHORT).show()
                    }
                }

                btnHapus.setOnClickListener {
                    AlertDialog.Builder(requireContext())
                        .setTitle("Hapus Obat")
                        .setMessage("Apakah Anda yakin ingin menghapus jadwal obat '$nama'?")
                        .setPositiveButton("Ya") { dialog, _ ->
                            hapusObatDariPref(i)
                            Toast.makeText(requireContext(), "Obat '$nama' berhasil dihapus!", Toast.LENGTH_SHORT).show()
                            dialog.dismiss()
                            muatDaftarObat()
                        }
                        .setNegativeButton("Batal") { dialog, _ ->
                            dialog.dismiss()
                        }
                        .show()
                }

                binding.containerObatList.addView(cardView)
            }
        }
    }

    private fun hapusObatDariPref(index: Int) {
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