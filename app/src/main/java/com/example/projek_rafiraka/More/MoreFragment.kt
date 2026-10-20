package com.example.projek_rafiraka.More

import android.content.Context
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
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.projek_rafiraka.R
import com.example.projek_rafiraka.databinding.FragmentMoreBinding
import org.json.JSONArray

class MoreFragment : Fragment() {

    private var _binding: FragmentMoreBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoreBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.title = "Riwayat Minum Obat"

        // Tombol Hapus Semua Riwayat dengan AlertDialog Konfirmasi
        binding.btnClearRiwayat.setOnClickListener {
            val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
            val riwayatJsonStr = sharedPref.getString("riwayat_obat_json", "[]")
            val jsonArray = JSONArray(riwayatJsonStr)

            if (jsonArray.length() == 0) {
                Toast.makeText(requireContext(), "Riwayat sudah kosong!", Toast.LENGTH_SHORT).show()
            } else {
                AlertDialog.Builder(requireContext())
                    .setTitle("Hapus Semua Riwayat")
                    .setMessage("Apakah Anda yakin ingin menghapus semua riwayat minum obat?")
                    .setPositiveButton("Ya") { dialog, _ ->
                        sharedPref.edit().remove("riwayat_obat_json").apply()
                        Toast.makeText(requireContext(), "Semua riwayat berhasil dihapus!", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                        muatRiwayatObat()
                    }
                    .setNegativeButton("Batal") { dialog, _ ->
                        dialog.dismiss()
                    }
                    .show()
            }
        }

        muatRiwayatObat()
    }

    private fun muatRiwayatObat() {
        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val riwayatJsonStr = sharedPref.getString("riwayat_obat_json", "[]")
        val jsonArray = JSONArray(riwayatJsonStr)

        binding.containerRiwayatList.removeAllViews()

        if (jsonArray.length() == 0) {
            val tvEmpty = TextView(requireContext())
            tvEmpty.text = "Belum ada riwayat Obat yang diminum."
            tvEmpty.textSize = 14f
            tvEmpty.setPadding(0, 16, 0, 16)
            binding.containerRiwayatList.addView(tvEmpty)
        } else {
            for (i in 0 until jsonArray.length()) {
                val item = jsonArray.getJSONObject(i)
                val nama = item.getString("nama")
                val dosis = item.getString("dosis")
                val waktuRealtime = item.getString("waktuRealtime")
                val imageUriStr = item.optString("imageUri", "")

                val cardView = layoutInflater.inflate(R.layout.item_obat_home, binding.containerRiwayatList, false)
                val tvNama = cardView.findViewById<TextView>(R.id.tvNamaObatCard)
                val tvDetail = cardView.findViewById<TextView>(R.id.tvDetailObatCard)
                val imgObat = cardView.findViewById<ImageView>(R.id.imgObatCard)
                val cbSudah = cardView.findViewById<CheckBox>(R.id.cbSudahMinum)
                val btnHapus = cardView.findViewById<TextView>(R.id.btnHapusObat)

                // Di riwayat: Checkbox tercentang & nonaktif, tombol strip/hapus disembunyikan
                cbSudah.isChecked = true
                cbSudah.isEnabled = false
                btnHapus.visibility = View.GONE

                tvNama.text = nama
                tvDetail.text = "Diminum: $waktuRealtime • $dosis"

                if (imageUriStr.isNotEmpty()) {
                    try {
                        imgObat.setImageURI(Uri.parse(imageUriStr))
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                binding.containerRiwayatList.addView(cardView)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}