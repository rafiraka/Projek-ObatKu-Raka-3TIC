package com.example.projek_rafiraka

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.projek_rafiraka.databinding.ItemKatalogObatBinding

class KatalogObatAdapter(
    private val obatList: List<ObatModel>,
    private val onItemClick: (ObatModel) -> Unit
) : RecyclerView.Adapter<KatalogObatAdapter.ObatViewHolder>() {

    inner class ObatViewHolder(val binding: ItemKatalogObatBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ObatViewHolder {
        val binding = ItemKatalogObatBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ObatViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ObatViewHolder, position: Int) {
        val item = obatList[position]
        with(holder.binding) {
            tvProductName.text = item.name
            tvProductPrice.text = item.price
            Glide.with(holder.itemView.context)
                .load(item.imageUrl)
                .into(imgProduct)

            root.setOnClickListener { onItemClick(item) }
        }
    }

    override fun getItemCount(): Int = obatList.size
}