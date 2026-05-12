package com.sante.priceindex.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sante.priceindex.databinding.ItemBoardPriceBinding
import com.sante.priceindex.model.Product

class BoardAdapter : RecyclerView.Adapter<BoardAdapter.BoardViewHolder>() {

    private var products: List<Product> = emptyList()

    fun submitList(list: List<Product>) {
        products = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BoardViewHolder {
        val binding = ItemBoardPriceBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BoardViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BoardViewHolder, position: Int) {
        holder.bind(products[position])
    }

    override fun getItemCount(): Int = products.size

    class BoardViewHolder(private val binding: ItemBoardPriceBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(product: Product) {
            binding.tvBoardProductName.text = product.productName
            binding.tvBoardPrice.text = "Rs ${String.format("%.2f", product.sellingPrice)}/kg"
        }
    }
}
