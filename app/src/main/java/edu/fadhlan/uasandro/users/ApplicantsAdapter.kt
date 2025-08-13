package edu.fadhlan.uasandro.users

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import edu.fadhlan.uasandro.data.local.ApplicantEntity
import edu.fadhlan.uasandro.databinding.ItemApplicantBinding

class ApplicantsAdapter(
    private val onClick: (nik: String) -> Unit
) : ListAdapter<ApplicantEntity, ApplicantsAdapter.VH>(DIFF) {

    object DIFF : DiffUtil.ItemCallback<ApplicantEntity>() {
        override fun areItemsTheSame(oldItem: ApplicantEntity, newItem: ApplicantEntity): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: ApplicantEntity, newItem: ApplicantEntity): Boolean =
            oldItem == newItem
    }

    inner class VH(private val binding: ItemApplicantBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ApplicantEntity) {
            binding.txtName.text = item.name
            binding.txtNik.text = item.nik
            binding.root.setOnClickListener { onClick(item.nik) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemApplicantBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }
}


