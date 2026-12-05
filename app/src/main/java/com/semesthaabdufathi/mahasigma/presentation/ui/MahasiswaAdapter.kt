package com.semesthaabdufathi.mahasigma.presentation.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.semesthaabdufathi.mahasigma.R
import com.semesthaabdufathi.mahasigma.databinding.ItemMahasiswaBinding
import com.semesthaabdufathi.mahasigma.domain.model.Mahasiswa

class MahasiswaAdapter(
    private val onItemClick: (Mahasiswa) -> Unit,
    private val onDeleteClick: (Mahasiswa) -> Unit
) : ListAdapter<Mahasiswa, MahasiswaAdapter.MahasiswaViewHolder>(DiffCallback) {

    inner class MahasiswaViewHolder(
        private val binding: ItemMahasiswaBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private val context = binding.root.context
        private val notchedDrawable = NotchedCardDrawable(
            initialColor = ContextCompat.getColor(context, R.color.dark_primary),
            cornerRadiusPx = context.resources.getDimension(R.dimen.radius_card_list),
            notchRadiusPx = context.resources.displayMetrics.density * 54f
        )

        init {
            binding.cardNotchedContainer.background = notchedDrawable
        }

        fun bind(item: Mahasiswa, position: Int) {
            // Warna kartu selang-seling #0D1F1D dan #122624 untuk menciptakan ritme visual
            val cardColorRes = if (position % 2 == 0) {
                R.color.dark_primary
            } else {
                R.color.dark_secondary
            }
            notchedDrawable.setCardColor(ContextCompat.getColor(context, cardColorRes))

            binding.tvNim.text = context.getString(R.string.item_nim_format, item.nim)
            binding.tvNama.text = item.nama
            binding.tvJurusan.text = item.jurusan
            binding.tvAngkatanBadge.text =
                context.getString(R.string.item_angkatan_badge, item.angkatan)
            binding.tvEmail.text = item.email

            binding.root.setOnClickListener { onItemClick(item) }
            binding.btnActionArrow.setOnClickListener { onItemClick(item) }
            binding.btnDelete.setOnClickListener { onDeleteClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MahasiswaViewHolder {
        val binding = ItemMahasiswaBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MahasiswaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MahasiswaViewHolder, position: Int) {
        holder.bind(getItem(position), position)
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Mahasiswa>() {
        override fun areItemsTheSame(oldItem: Mahasiswa, newItem: Mahasiswa): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Mahasiswa, newItem: Mahasiswa): Boolean {
            return oldItem == newItem
        }
    }
}