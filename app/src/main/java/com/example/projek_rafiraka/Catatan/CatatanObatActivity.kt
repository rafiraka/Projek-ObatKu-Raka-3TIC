package com.example.projek_rafiraka.Catatan

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projek_rafiraka.data.AppDatabase
import com.example.projek_rafiraka.data.entity.CatatanEntity
import com.example.projek_rafiraka.databinding.ActivityCatatanObatBinding
import kotlinx.coroutines.launch

class CatatanObatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCatatanObatBinding
    private lateinit var db: AppDatabase
    private lateinit var adapter: CatatanAdapter
    private val listCatatan = mutableListOf<CatatanEntity>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCatatanObatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationIcon(android.R.drawable.ic_menu_revert)
        binding.toolbar.setNavigationOnClickListener { finish() }

        db = AppDatabase.getInstance(this)
        adapter = CatatanAdapter(listCatatan) { catatan -> hapusCatatan(catatan) }

        binding.rvCatatan.layoutManager = LinearLayoutManager(this)
        binding.rvCatatan.adapter = adapter

        binding.fabAddCatatan.setOnClickListener {
            startActivity(Intent(this, CatatanFormActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        muatDataCatatan()
    }

    private fun muatDataCatatan() {
        lifecycleScope.launch {
            val result = db.catatanDao().getAll()
            listCatatan.clear()
            listCatatan.addAll(result)
            adapter.notifyDataSetChanged()
        }
    }

    private fun hapusCatatan(catatan: CatatanEntity) {
        lifecycleScope.launch {
            db.catatanDao().delete(catatan)
            muatDataCatatan()
        }
    }
}