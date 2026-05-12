package com.sante.priceindex.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.appcompat.widget.SearchView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.sante.priceindex.database.AppDatabase
import com.sante.priceindex.databinding.FragmentPricesBinding
import com.sante.priceindex.repository.AppRepository
import com.sante.priceindex.utils.PrefManager
import com.sante.priceindex.viewmodel.MainViewModel
import com.sante.priceindex.viewmodel.ViewModelFactory
import com.sante.priceindex.adapter.ProductAdapter

class PricesFragment : Fragment() {
    private var _binding: FragmentPricesBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: ProductAdapter

    private var fullProductList: List<com.sante.priceindex.model.Product> = emptyList()

    private val viewModel: MainViewModel by viewModels {
        val database = AppDatabase.getDatabase(requireContext())
        val repository = AppRepository(database.appDao())
        val prefManager = PrefManager(requireContext())
        ViewModelFactory(repository, prefManager)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentPricesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Setup RecyclerView
        adapter = ProductAdapter()
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter
        styleSearchView()

        viewModel.allProducts.observe(viewLifecycleOwner) { products ->
            fullProductList = products
            adapter.submitList(products)
        }

        // Search logic
        binding.searchView.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false
            override fun onQueryTextChange(newText: String?): Boolean {
                val filteredList = if (newText.isNullOrBlank()) {
                    fullProductList
                } else {
                    fullProductList.filter {
                        it.productName.contains(newText, ignoreCase = true)
                    }
                }
                adapter.submitList(filteredList)
                return true
            }
        })

        // Refresh logic
        binding.btnRefresh.setOnClickListener {
            Toast.makeText(requireContext(), "Fetching mock Firebase Mandi prices...", Toast.LENGTH_SHORT).show()
            viewModel.refreshDailyPricesFromCentralDatabase()
            binding.searchView.setQuery("", false)
            binding.searchView.clearFocus()
        }

    }

    private fun styleSearchView() {
        val searchText = binding.searchView.findViewById<TextView>(androidx.appcompat.R.id.search_src_text)
        val searchHint = binding.searchView.findViewById<TextView>(androidx.appcompat.R.id.search_src_text)
        val searchIcon = binding.searchView.findViewById<ImageView>(androidx.appcompat.R.id.search_mag_icon)
        val closeIcon = binding.searchView.findViewById<ImageView>(androidx.appcompat.R.id.search_close_btn)

        searchText?.setTextColor(ContextCompat.getColor(requireContext(), com.sante.priceindex.R.color.phonepe_text))
        searchHint?.setHintTextColor(ContextCompat.getColor(requireContext(), com.sante.priceindex.R.color.phonepe_muted))
        searchIcon?.setColorFilter(ContextCompat.getColor(requireContext(), com.sante.priceindex.R.color.phonepe_primary_strong))
        closeIcon?.setColorFilter(ContextCompat.getColor(requireContext(), com.sante.priceindex.R.color.phonepe_primary_strong))
        binding.searchView.findViewById<View>(androidx.appcompat.R.id.search_plate)?.setBackgroundColor(
            ContextCompat.getColor(requireContext(), com.sante.priceindex.R.color.phonepe_surface_alt)
        )
    }



    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
