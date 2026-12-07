package com.example.projek_rafiraka.Catatan

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.projek_rafiraka.data.entity.CatatanEntity
import com.example.projek_rafiraka.databinding.ItemCatatanBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class CatatanAdapter(
    private val listCatatan: List<CatatanEntity>,
    private val onDelete: (CatatanEntity) -> Unit
) : RecyclerView.Adapter<CatatanAdapter.CatatanViewHolder>() {

    class CatatanViewHolder(val binding: ItemCatatanBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CatatanViewHolder {
        val binding = ItemCatatanBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return CatatanViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CatatanViewHolder, position: Int) {
        val item = listCatatan[position]
        holder.binding.tvKategoriCatatan.text = item.kategori
        holder.binding.tvJudulCatatan.text = item.judul
        holder.binding.tvIsiCatatan.text = item.isi

        holder.binding.btnDeleteCatatan.setOnClickListener {
            MaterialAlertDialogBuilder(holder.itemView.context)
                .setTitle("Hapus Catatan")
                .setMessage("Yakin ingin menghapus catatan '${item.judul}'?")
                .setPositiveButton("Ya") { _, _ -> onDelete(item) }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    override fun getItemCount(): Int = listCatatan.size
}