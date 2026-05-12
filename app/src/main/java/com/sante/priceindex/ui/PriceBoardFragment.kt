package com.sante.priceindex.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.sante.priceindex.adapter.BoardAdapter
import com.sante.priceindex.database.AppDatabase
import com.sante.priceindex.databinding.FragmentPriceBoardBinding
import com.sante.priceindex.repository.AppRepository
import com.sante.priceindex.utils.PrefManager
import com.sante.priceindex.viewmodel.MainViewModel
import com.sante.priceindex.viewmodel.ViewModelFactory

import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class PriceBoardFragment : Fragment() {
    private var _binding: FragmentPriceBoardBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: BoardAdapter

    private val viewModel: MainViewModel by viewModels {
        val database = AppDatabase.getDatabase(requireContext())
        val repository = AppRepository(database.appDao())
        val prefManager = PrefManager(requireContext())
        ViewModelFactory(repository, prefManager)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentPriceBoardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = BoardAdapter()
        binding.rvBoard.layoutManager = LinearLayoutManager(requireContext())
        binding.rvBoard.adapter = adapter

        viewModel.allProducts.observe(viewLifecycleOwner) { products ->
            adapter.submitList(products)
        }

        // Auto-scroll logic
        viewLifecycleOwner.lifecycleScope.launch {
            while (isActive) {
                delay(3000)
                if (adapter.itemCount > 0) {
                    val layoutManager = binding.rvBoard.layoutManager as LinearLayoutManager
                    val lastVisible = layoutManager.findLastVisibleItemPosition()
                    if (lastVisible < adapter.itemCount - 1) {
                        binding.rvBoard.smoothScrollToPosition(lastVisible + 2) // Scroll down by 2 items
                    } else {
                        binding.rvBoard.scrollToPosition(0)
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
