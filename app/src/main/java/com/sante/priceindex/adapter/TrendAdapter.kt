package com.sante.priceindex.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.sante.priceindex.R
import com.sante.priceindex.databinding.ItemTrendBinding
import com.sante.priceindex.model.Product

class TrendAdapter(
    private val onItemClick: (Product) -> Unit
) : ListAdapter<Product, TrendAdapter.TrendViewHolder>(DiffCallback) {
    private var selectedProductId: Int = -1

    fun setSelectedProduct(productId: Int) {
        selectedProductId = productId
        notifyDataSetChanged()
    }

    class TrendViewHolder(private val binding: ItemTrendBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(product: Product, isSelected: Boolean, onItemClick: (Product) -> Unit) {
            binding.tvProductName.text = product.productName
            binding.tvPrice.text = "Rs ${String.format("%.2f", product.sellingPrice)}"

            val context = binding.root.context
            val cardBackground = if (isSelected) R.color.trends_accent else R.color.trends_surface
            val strokeColor = if (isSelected) R.color.trends_accent else R.color.trends_border
            val titleColor = if (isSelected) R.color.black else R.color.trends_text
            val subtitleColor = if (isSelected) R.color.black else R.color.trends_muted

            binding.root.setCardBackgroundColor(ContextCompat.getColor(context, cardBackground))
            binding.root.strokeColor = ContextCompat.getColor(context, strokeColor)
            binding.tvProductName.setTextColor(ContextCompat.getColor(context, titleColor))
            binding.tvPrice.setTextColor(ContextCompat.getColor(context, titleColor))
            binding.tvPriceLabel.setTextColor(ContextCompat.getColor(context, subtitleColor))

            when (product.trend) {
                "UP" -> {
                    binding.tvTrendPercentage.text = "Rising"
                    binding.tvTrendPercentage.setTextColor(ContextCompat.getColor(context, if (isSelected) R.color.black else R.color.trend_up))
                    binding.ivTrendIcon.setImageResource(android.R.drawable.arrow_up_float)
                    binding.ivTrendIcon.setColorFilter(ContextCompat.getColor(context, if (isSelected) R.color.black else R.color.trend_up))
                }
                "DOWN" -> {
                    binding.tvTrendPercentage.text = "Cooling"
                    binding.tvTrendPercentage.setTextColor(ContextCompat.getColor(context, if (isSelected) R.color.black else R.color.trend_down))
                    binding.ivTrendIcon.setImageResource(android.R.drawable.arrow_down_float)
                    binding.ivTrendIcon.setColorFilter(ContextCompat.getColor(context, if (isSelected) R.color.black else R.color.trend_down))
                }
                else -> {
                    binding.tvTrendPercentage.text = "Stable"
                    binding.tvTrendPercentage.setTextColor(ContextCompat.getColor(context, if (isSelected) R.color.black else R.color.trend_stable))
                    binding.ivTrendIcon.setImageResource(android.R.drawable.ic_menu_more)
                    binding.ivTrendIcon.setColorFilter(ContextCompat.getColor(context, if (isSelected) R.color.black else R.color.trend_stable))
                }
            }

            binding.root.setOnClickListener { onItemClick(product) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrendViewHolder {
        val binding = ItemTrendBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TrendViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TrendViewHolder, position: Int) {
        val product = getItem(position)
        holder.bind(product, product.id == selectedProductId, onItemClick)
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem == newItem
        }
    }
}
