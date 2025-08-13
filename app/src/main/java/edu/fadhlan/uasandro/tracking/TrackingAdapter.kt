package edu.fadhlan.uasandro.tracking

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import edu.fadhlan.uasandro.databinding.ItemContractBinding
import edu.fadhlan.uasandro.data.local.ContractEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TrackingAdapter : ListAdapter<ContractEntity, TrackingAdapter.VH>(DIFF) {

	object DIFF : DiffUtil.ItemCallback<ContractEntity>() {
		override fun areItemsTheSame(oldItem: ContractEntity, newItem: ContractEntity): Boolean =
			oldItem.id == newItem.id

		override fun areContentsTheSame(oldItem: ContractEntity, newItem: ContractEntity): Boolean =
			oldItem == newItem
	}

	inner class VH(private val binding: ItemContractBinding) : RecyclerView.ViewHolder(binding.root) {
		fun bind(item: ContractEntity) {
			binding.txtInstitution.text = item.institution
			val df = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
			binding.txtDateRange.text = "${df.format(Date(item.startDate))} - ${df.format(Date(item.endDate))}"
			binding.txtNik.text = item.applicantNik
			binding.txtStatus.text = item.status
			val ctx = binding.root.context
			val bgRes = if (item.status.equals("Selesai", ignoreCase = true)) {
				ctx.resources.getIdentifier("bg_chip_status_done", "drawable", ctx.packageName)
			} else {
				ctx.resources.getIdentifier("bg_chip_status_active", "drawable", ctx.packageName)
			}
			if (bgRes != 0) binding.txtStatus.setBackgroundResource(bgRes)
		}
	}

	override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
		val binding = ItemContractBinding.inflate(LayoutInflater.from(parent.context), parent, false)
		return VH(binding)
	}

	override fun onBindViewHolder(holder: VH, position: Int) {
		holder.bind(getItem(position))
	}
}


