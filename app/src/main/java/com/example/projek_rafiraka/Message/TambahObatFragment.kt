package com.example.projek_rafiraka.Message

import android.app.TimePickerDialog
import android.content.Context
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

// Import R dan MainActivity dari package utama
import com.example.projek_rafiraka.R
import com.example.projek_rafiraka.MainActivity
// Import Binding sesuai dengan fragment_tambah_obat.xml
import com.example.projek_rafiraka.databinding.FragmentTambahObatBinding

import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar

class TambahObatFragment : Fragment() {

    private var _binding: FragmentTambahObatBinding? = null
    private val binding get() = _binding!!
    private var selectedImageUri: Uri? = null

    // Mengambil foto dan menyimpannya langsung ke Internal Storage aplikasi
    private val getImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { inputUri ->
            val internalUri = saveImageToInternalStorage(inputUri)
            if (internalUri != null) {
                selectedImageUri = internalUri
                binding.imgPreviewObat.setImageURI(internalUri)
            } else {
                Toast.makeText(requireContext(), "Gagal memuat foto obat", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTambahObatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.title = "Tambah Obat"

        binding.btnPilihFoto.setOnClickListener {
            getImage.launch("image/*")
        }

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
                Toast.makeText(requireContext(), "Harap isi nama, dosis, dan jam obat!", Toast.LENGTH_SHORT).show()
            } else {
                simpanObatKePref(nama, dosis, waktuGabungan, imageUriString)
                Toast.makeText(requireContext(), "Obat '$nama' berhasil disimpan!", Toast.LENGTH_SHORT).show()
                pindahKeBeranda()
            }
        }

        binding.btnBatal.setOnClickListener {
            pindahKeBeranda()
        }
    }

    private fun setupTimePicker(editText: EditText) {
        editText.setOnClickListener {
            val calendar = Calendar.getInstance()
            val hour = calendar.get(Calendar.HOUR_OF_DAY)
            val minute = calendar.get(Calendar.MINUTE)

            TimePickerDialog(
                requireContext(),
                { _, selectedHour, selectedMinute ->
                    val timeString = String.format("%02d:%02d", selectedHour, selectedMinute)
                    editText.setText(timeString)
                },
                hour,
                minute,
                true
            ).show()
        }
    }

    // berFungsi penolong untuk menyalin file gambar ke internal storage
    private fun saveImageToInternalStorage(uri: Uri): Uri? {
        return try {
            val inputStream = requireContext().contentResolver.openInputStream(uri) ?: return null
            val fileName = "obat_${System.currentTimeMillis()}.jpg"
            val file = File(requireContext().filesDir, fileName)
            val outputStream = FileOutputStream(file)

            inputStream.copyTo(outputStream)
            inputStream.close()
            outputStream.close()

            Uri.fromFile(file)
        } catch (e: Exception) {
            e.printStackTrace()
            null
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

    private fun pindahKeBeranda() {
        val mainActivity = activity as? MainActivity
        mainActivity?.navigateToTab(R.id.nav_beranda)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}