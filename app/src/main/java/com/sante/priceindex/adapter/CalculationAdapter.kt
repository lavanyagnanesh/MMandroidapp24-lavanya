package com.sante.priceindex.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.sante.priceindex.databinding.ItemCalculationBinding
import com.sante.priceindex.model.Calculation
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CalculationAdapter : ListAdapter<Calculation, CalculationAdapter.CalculationViewHolder>(CalculationDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CalculationViewHolder {
        val binding = ItemCalculationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CalculationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CalculationViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class CalculationViewHolder(private val binding: ItemCalculationBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(calculation: Calculation) {
            binding.tvProductName.text = calculation.productName
            binding.tvInvestment.text = "Rs ${String.format("%.2f", calculation.investment)}"
            binding.tvSavingsChip.text = "Saved Rs ${String.format("%.2f", calculation.profit)}"
            val savingsRate = if (calculation.investment > 0) {
                (calculation.profit / calculation.investment) * 100
            } else {
                0.0
            }
            binding.tvSavingsRate.text = "${String.format("%.1f", savingsRate)}%"
            
            val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
            binding.tvDate.text = sdf.format(Date(calculation.date))
        }
    }
}

class CalculationDiffCallback : DiffUtil.ItemCallback<Calculation>() {
    override fun areItemsTheSame(oldItem: Calculation, newItem: Calculation): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: Calculation, newItem: Calculation): Boolean {
        return oldItem == newItem
    }
}
