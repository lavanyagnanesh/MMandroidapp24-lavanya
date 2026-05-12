package com.sante.priceindex.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.sante.priceindex.databinding.ItemEarningBinding
import com.sante.priceindex.model.Earning
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EarningAdapter : ListAdapter<Earning, EarningAdapter.EarningViewHolder>(EarningDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EarningViewHolder {
        val binding = ItemEarningBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return EarningViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EarningViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class EarningViewHolder(private val binding: ItemEarningBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(earning: Earning) {
            binding.tvNetProfit.text = "Rs ${String.format("%.2f", earning.netProfit)}"
            binding.tvSales.text = "Sales Rs ${String.format("%.2f", earning.sales)}"
            binding.tvExpenses.text = "Expenses Rs ${String.format("%.2f", earning.expenses)}"

            val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
            binding.tvDate.text = formatter.format(Date(earning.date))
        }
    }
}

class EarningDiffCallback : DiffUtil.ItemCallback<Earning>() {
    override fun areItemsTheSame(oldItem: Earning, newItem: Earning): Boolean = oldItem.id == newItem.id

    override fun areContentsTheSame(oldItem: Earning, newItem: Earning): Boolean = oldItem == newItem
}
