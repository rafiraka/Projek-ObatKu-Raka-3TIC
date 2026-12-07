package com.example.projek_rafiraka.Supabase

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.projek_rafiraka.databinding.ItemSupabaseBinding

data class SupabaseDisplayItem(
    val id: Int,
    val badge: String,
    val judul: String,
    val deskripsi: String,
    val rawObat: ObatSupabase? = null,
    val rawKonsultasi: KonsultasiSupabase? = null
)

class SupabaseAdapter(
    private val items: MutableList<SupabaseDisplayItem>,
    private val onEditClick: (SupabaseDisplayItem) -> Unit,
    private val onDeleteClick: (SupabaseDisplayItem) -> Unit
) : RecyclerView.Adapter<SupabaseAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemSupabaseBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSupabaseBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.binding.apply {
            tvBadgeSupabase.text = item.badge
            tvJudulSupabase.text = item.judul
            tvDeskripsiSupabase.text = item.deskripsi

            btnEditSupabase.setOnClickListener { onEditClick(item) }
            btnHapusSupabase.setOnClickListener { onDeleteClick(item) }
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<SupabaseDisplayItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}