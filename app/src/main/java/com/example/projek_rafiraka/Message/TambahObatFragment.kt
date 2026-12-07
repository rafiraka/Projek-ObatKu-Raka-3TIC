package com.example.projek_rafiraka.Message

import android.Manifest
import android.app.TimePickerDialog
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.projek_rafiraka.MainActivity
import com.example.projek_rafiraka.R
import com.example.projek_rafiraka.Supabase.ObatSupabase
import com.example.projek_rafiraka.Supabase.SupabaseClient
import com.example.projek_rafiraka.data.AppDatabase
import com.example.projek_rafiraka.data.entity.CatatanEntity
import com.example.projek_rafiraka.databinding.FragmentTambahObatBinding
import com.example.projek_rafiraka.notification.AlarmHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar

class TambahObatFragment : Fragment() {

    private var _binding: FragmentTambahObatBinding? = null
    private val binding get() = _binding!!
    private var selectedImageUri: Uri? = null

    private var isEditMode = false
    private var editIndex = -1
    private var existingSupabaseId = -1
    private var oldNamaObat = ""
    private var oldWaktuObat = ""

    private val requestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Toast.makeText(
                requireContext(),
                "Izin notifikasi ditolak, pengingat jam minum obat tidak akan muncul.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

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

        // Meminta izin notifikasi pada perangkat Android 13 (API 33) ke atas
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.title = "Tambah Obat"

        val daftarKategori = arrayOf("Semua Obat", "Keras", "Vitamin", "Suplemen", "Resep", "Dll")
        val adapterKategori = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            daftarKategori
        )
        binding.spinnerKategori.adapter = adapterKategori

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

        cekModeEdit(daftarKategori)

        binding.btnSimpan.setOnClickListener {
            val nama = binding.etNamaObat.text.toString().trim()
            val dosis = binding.etDosisObat.text.toString().trim()

            val anjuran = if (binding.rbSebelumMakan.isChecked) {
                "Sebelum Makan"
            } else {
                "Sesudah Makan"
            }

            val kategoriPilihan = binding.spinnerKategori.selectedItem?.toString() ?: "Semua Obat"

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
                prosesSimpanDanSinkron(nama, dosis, waktuGabungan, anjuran, kategoriPilihan, imageUriString)
            }
        }

        binding.btnBatal.setOnClickListener {
            resetForm()
            pindahKeBeranda()
        }
    }

    private fun cekModeEdit(daftarKategori: Array<String>) {
        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        editIndex = sharedPref.getInt("edit_obat_index", -1)

        if (editIndex != -1) {
            isEditMode = true
            (requireActivity() as AppCompatActivity).supportActionBar?.title = "Edit Jadwal Obat"
            binding.btnSimpan.text = "UPDATE OBAT"

            val existingJson = sharedPref.getString("daftar_obat_json", "[]")
            val jsonArray = JSONArray(existingJson)

            if (editIndex < jsonArray.length()) {
                val item = jsonArray.getJSONObject(editIndex)
                existingSupabaseId = item.optInt("supabaseId", -1)
                oldNamaObat = item.getString("nama")
                oldWaktuObat = item.getString("waktu")

                binding.etNamaObat.setText(oldNamaObat)
                binding.etDosisObat.setText(item.getString("dosis"))

                val anjuran = item.optString("anjuran", "Sesudah Makan")
                if (anjuran == "Sebelum Makan") {
                    binding.rbSebelumMakan.isChecked = true
                } else {
                    binding.rbSesudahMakan.isChecked = true
                }

                val kategori = item.optString("kategori", "Semua Obat")
                val posKategori = daftarKategori.indexOf(kategori)
                if (posKategori >= 0) binding.spinnerKategori.setSelection(posKategori)

                val waktuList = oldWaktuObat.split(",").map { it.trim() }
                when (waktuList.size) {
                    1 -> {
                        binding.rb1x.isChecked = true
                        binding.etWaktu1.setText(waktuList[0])
                    }
                    2 -> {
                        binding.rb2x.isChecked = true
                        binding.etWaktu1.setText(waktuList[0])
                        binding.etWaktu2.setText(waktuList[1])
                    }
                    else -> {
                        binding.rb3x.isChecked = true
                        if (waktuList.isNotEmpty()) binding.etWaktu1.setText(waktuList[0])
                        if (waktuList.size > 1) binding.etWaktu2.setText(waktuList[1])
                        if (waktuList.size > 2) binding.etWaktu3.setText(waktuList[2])
                    }
                }

                val imgStr = item.optString("imageUri", "")
                if (imgStr.isNotEmpty()) {
                    try {
                        selectedImageUri = Uri.parse(imgStr)
                        binding.imgPreviewObat.setImageURI(selectedImageUri)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }

    private fun prosesSimpanDanSinkron(
        nama: String,
        dosis: String,
        waktu: String,
        anjuran: String,
        kategori: String,
        imageUri: String
    ) {
        binding.btnSimpan.isEnabled = false
        binding.btnSimpan.text = "MENYIMPAN..."
        val appContext = requireContext().applicationContext
        val editModeSaatIni = isEditMode
        val supabaseIdSaatIni = existingSupabaseId
        val oldNamaSaatIni = oldNamaObat
        val oldWaktuSaatIni = oldWaktuObat

        viewLifecycleOwner.lifecycleScope.launch {
            // 1. Simpan ke Room Database Lokal (SQLite) di Thread IO
            withContext(Dispatchers.IO) {
                try {
                    val db = AppDatabase.getInstance(appContext)
                    db.catatanDao().insert(
                        CatatanEntity(
                            judul = if (editModeSaatIni) "$nama (Diperbarui)" else nama,
                            isi = "Dosis: $dosis • Jadwal: $waktu ($anjuran)",
                            kategori = kategori
                        )
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            // 2. Simpan / Update ke SharedPreferences secara instan
            simpanAtauUpdatePref(nama, dosis, waktu, anjuran, kategori, imageUri, supabaseIdSaatIni)

            // 3. Batalkan alarm lama jika mode edit, lalu jadwalkan alarm pengingat baru
            if (editModeSaatIni && oldNamaSaatIni.isNotEmpty() && oldWaktuSaatIni.isNotEmpty()) {
                AlarmHelper.batalkanSemuaJam(appContext, oldNamaSaatIni, oldWaktuSaatIni)
            }
            AlarmHelper.jadwalkanSemuaJam(appContext, nama, dosis, anjuran, waktu)

            // 4. Langsung tampilkan pesan berhasil & pindah ke Beranda tanpa menunggu timeout jaringan
            if (isAdded) {
                Toast.makeText(requireContext(), "Jadwal obat '$nama' berhasil disimpan!", Toast.LENGTH_SHORT).show()
                resetForm()
                binding.btnSimpan.text = "SIMPAN OBAT"
                binding.btnSimpan.isEnabled = true
                pindahKeBeranda()
            }

            // 5. Sinkronisasi ke Cloud Supabase di latar belakang dengan diagnostik Logcat
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    Log.d("SUPABASE_SYNC", "Mulai mengirim obat '$nama' ke Supabase...")
                    val obatCloud = ObatSupabase(
                        namaObat = nama,
                        kategori = kategori,
                        dosis = dosis,
                        keterangan = "Jadwal: $waktu ($anjuran)"
                    )

                    val response = if (editModeSaatIni && supabaseIdSaatIni != -1) {
                        SupabaseClient.api.updateObat("eq.$supabaseIdSaatIni", obatCloud)
                    } else {
                        SupabaseClient.api.insertObat(obatCloud)
                    }

                    if (response.isSuccessful) {
                        Log.d("SUPABASE_SYNC", "SUKSES MASUK KE SUPABASE: ${response.body()}")
                        val newId = response.body()?.firstOrNull()?.id ?: -1
                        if (!editModeSaatIni && newId != -1) {
                            updateSupabaseIdDiPref(appContext, nama, waktu, newId)
                        }
                    } else {
                        val errorText = response.errorBody()?.string()
                        Log.e("SUPABASE_SYNC", "GAGAL HTTP ${response.code()}: $errorText")
                    }
                } catch (e: Exception) {
                    Log.e("SUPABASE_SYNC", "ERROR JARINGAN: ${e.message}", e)
                }
            }
        }
    }

    private fun updateSupabaseIdDiPref(context: Context, nama: String, waktu: String, newSupabaseId: Int) {
        val sharedPref = context.getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val existingJson = sharedPref.getString("daftar_obat_json", "[]")
        val jsonArray = JSONArray(existingJson)

        for (i in 0 until jsonArray.length()) {
            val item = jsonArray.getJSONObject(i)
            if (item.getString("nama") == nama && item.getString("waktu") == waktu) {
                item.put("supabaseId", newSupabaseId)
                jsonArray.put(i, item)
                break
            }
        }
        sharedPref.edit().putString("daftar_obat_json", jsonArray.toString()).apply()
    }

    private fun simpanAtauUpdatePref(
        nama: String,
        dosis: String,
        waktu: String,
        anjuran: String,
        kategori: String,
        imageUri: String,
        supabaseId: Int
    ) {
        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val existingJson = sharedPref.getString("daftar_obat_json", "[]")
        val jsonArray = JSONArray(existingJson)

        val objObat = JSONObject().apply {
            put("nama", nama)
            put("dosis", dosis)
            put("waktu", waktu)
            put("anjuran", anjuran)
            put("kategori", kategori)
            put("imageUri", imageUri)
            put("supabaseId", supabaseId)
        }

        if (isEditMode && editIndex in 0 until jsonArray.length()) {
            jsonArray.put(editIndex, objObat)
        } else {
            jsonArray.put(objObat)
        }

        sharedPref.edit()
            .putString("daftar_obat_json", jsonArray.toString())
            .remove("edit_obat_index")
            .apply()
    }

    private fun resetForm() {
        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        sharedPref.edit().remove("edit_obat_index").apply()
        isEditMode = false
        editIndex = -1
        existingSupabaseId = -1
        oldNamaObat = ""
        oldWaktuObat = ""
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

    private fun pindahKeBeranda() {
        val mainActivity = activity as? MainActivity
        mainActivity?.navigateToTab(R.id.nav_beranda)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}