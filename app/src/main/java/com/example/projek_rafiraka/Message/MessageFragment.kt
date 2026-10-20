package com.example.projek_rafiraka.Message

import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.projek_rafiraka.Home.HomeFragment
import com.example.projek_rafiraka.R
import com.example.projek_rafiraka.databinding.FragmentMessageBinding
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

class MessageFragment : Fragment() {

    private var _binding: FragmentMessageBinding? = null
    private val binding get() = _binding!!
    private var selectedImageUri: Uri? = null

    // ActivityResultLauncher untuk galeri
    private val getImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            binding.imgPreviewObat.setImageURI(it)

            // Izin akses URI agar bisa terus dibaca dari HomeFragment
            try {
                requireContext().contentResolver.takePersistableUriPermission(
                    it,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMessageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.title = "Tambah Obat"

        // Klik tombol pilih foto
        binding.btnPilihFoto.setOnClickListener {
            getImage.launch("image/*")
        }

        // Radio Button Frekuensi
        binding.rgFrekuensi.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.rb1x -> {
                    binding.etWaktu1.visibility = View.VISIBLE
                    binding.etWaktu2.visibility = View.GONE
                    binding.etWaktu3.visibility = View.GONE
                }
                R.id.rb2x -> {
                    binding.etWaktu1.visibility = View.VISIBLE
                    binding.etWaktu2.visibility = View.VISIBLE
                    binding.etWaktu3.visibility = View.GONE
                }
                R.id.rb3x -> {
                    binding.etWaktu1.visibility = View.VISIBLE
                    binding.etWaktu2.visibility = View.VISIBLE
                    binding.etWaktu3.visibility = View.VISIBLE
                }
            }
        }

        setupTimePicker(binding.etWaktu1)
        setupTimePicker(binding.etWaktu2)
        setupTimePicker(binding.etWaktu3)

        // Tombol Simpan
        binding.btnSimpan.setOnClickListener {
            val nama = binding.etNamaObat.text.toString().trim()
            val dosis = binding.etDosisObat.text.toString().trim()

            val waktuList = mutableListOf<String>()
            if (binding.etWaktu1.text.isNotEmpty()) waktuList.add(binding.etWaktu1.text.toString().trim())
            if (binding.rb2x.isChecked || binding.rb3x.isChecked) {
                if (binding.etWaktu2.text.isNotEmpty()) waktuList.add(binding.etWaktu2.text.toString().trim())
            }
            if (binding.rb3x.isChecked) {
                if (binding.etWaktu3.text.isNotEmpty()) waktuList.add(binding.etWaktu3.text.toString().trim())
            }

            val waktuGabungan = waktuList.joinToString(", ")
            val imageUriString = selectedImageUri?.toString() ?: ""

            if (nama.isEmpty() || dosis.isEmpty() || waktuGabungan.isEmpty()) {
                Toast.makeText(requireContext(), "Harap lengkapi nama, dosis, dan jam obat!", Toast.LENGTH_SHORT).show()
            } else {
                simpanObatKePref(nama, dosis, waktuGabungan, imageUriString)
                Toast.makeText(requireContext(), "Obat '$nama' berhasil disimpan!", Toast.LENGTH_SHORT).show()
                pindahKeHome()
            }
        }

        // Tombol Batal
        binding.btnBatal.setOnClickListener {
            pindahKeHome()
        }
    }

    private fun setupTimePicker(editText: EditText) {
        editText.setOnClickListener {
            val calendar = Calendar.getInstance()
            val hour = calendar.get(Calendar.HOUR_OF_DAY)
            val minute = calendar.get(Calendar.MINUTE)

            val timePickerDialog = TimePickerDialog(
                requireContext(),
                { _, selectedHour, selectedMinute ->
                    val timeString = String.format("%02d:%02d", selectedHour, selectedMinute)
                    editText.setText(timeString)
                },
                hour,
                minute,
                true
            )
            timePickerDialog.show()
        }
    }

    private fun simpanObatKePref(nama: String, dosis: String, waktu: String, imageUri: String) {
        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val existingJson = sharedPref.getString("daftar_obat_json", "[]")
        val jsonArray = JSONArray(existingJson)

        val newObject = JSONObject().apply {
            put("nama", nama)
            put("dosis", dosis)
            put("waktu", waktu)
            put("imageUri", imageUri)
        }
        jsonArray.put(newObject)

        sharedPref.edit().putString("daftar_obat_json", jsonArray.toString()).apply()
    }

    private fun pindahKeHome() {
        val baseActivity = activity as? com.example.projek_rafiraka.BaseActivity
        if (baseActivity != null) {
            baseActivity.supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, HomeFragment())
                .commit()
        } else {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, HomeFragment())
                .commit()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}