package com.sante.priceindex.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.sante.priceindex.adapter.CalculationAdapter
import com.sante.priceindex.database.AppDatabase
import com.sante.priceindex.databinding.FragmentSavingsBinding
import com.sante.priceindex.repository.AppRepository
import com.sante.priceindex.utils.PrefManager
import com.sante.priceindex.viewmodel.MainViewModel
import com.sante.priceindex.viewmodel.ViewModelFactory

class SavingsFragment : Fragment() {
    private var _binding: FragmentSavingsBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: CalculationAdapter

    private val viewModel: MainViewModel by viewModels {
        val database = AppDatabase.getDatabase(requireContext())
        val repository = AppRepository(database.appDao())
        val prefManager = PrefManager(requireContext())
        ViewModelFactory(repository, prefManager)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSavingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = CalculationAdapter()
        binding.rvCalculations.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCalculations.adapter = adapter

        viewModel.allCalculations.observe(viewLifecycleOwner) { calculations ->
            adapter.submitList(calculations.reversed()) // Show newest first
            
            // Savings is derived from the expected profit stored in calculator entries.
            val totalSavings = calculations.sumOf { it.profit }
            binding.tvTotalSavings.text = "Rs ${String.format("%.2f", totalSavings)}"
            binding.tvSavingsCount.text = "${calculations.size} savings records"
            binding.tvSavingsHint.text = if (calculations.isEmpty()) {
                "Run a profit calculation and save it to start this summary."
            } else {
                "Total expected savings from ${calculations.size} saved calculator entr${if (calculations.size == 1) "y" else "ies"}."
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
