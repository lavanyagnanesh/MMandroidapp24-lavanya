package com.sante.priceindex.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sante.priceindex.databinding.ItemPriceBinding
import com.sante.priceindex.model.Product

class ProductAdapter : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    private var products: List<Product> = emptyList()

    fun submitList(list: List<Product>) {
        products = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemPriceBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(products[position])
    }

    override fun getItemCount(): Int = products.size

    class ProductViewHolder(private val binding: ItemPriceBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(product: Product) {
            binding.tvProductName.text = product.productName
            binding.tvBuyingPrice.text = "Buy: Rs ${String.format("%.2f", product.buyingPrice)}"
            binding.tvSellingPrice.text = "Sell: Rs ${String.format("%.2f", product.sellingPrice)}"
            
            val context = binding.root.context
            when (product.trend) {
                "UP" -> {
                    binding.tvTrend.text = "RISING"
                    binding.tvTrend.setBackgroundResource(android.R.color.transparent)
                    binding.tvTrend.setTextColor(androidx.core.content.ContextCompat.getColor(context, com.sante.priceindex.R.color.trend_up))
                }
                "DOWN" -> {
                    binding.tvTrend.text = "COOLING"
                    binding.tvTrend.setBackgroundResource(android.R.color.transparent)
                    binding.tvTrend.setTextColor(androidx.core.content.ContextCompat.getColor(context, com.sante.priceindex.R.color.trend_down))
                }
                else -> {
                    binding.tvTrend.text = "STEADY"
                    binding.tvTrend.setBackgroundResource(android.R.color.transparent)
                    binding.tvTrend.setTextColor(androidx.core.content.ContextCompat.getColor(context, com.sante.priceindex.R.color.trend_stable))
                }
            }
        }
    }
}
