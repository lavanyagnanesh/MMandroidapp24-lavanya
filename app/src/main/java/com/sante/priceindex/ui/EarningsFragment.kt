package com.sante.priceindex.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.sante.priceindex.adapter.EarningAdapter
import com.sante.priceindex.database.AppDatabase
import com.sante.priceindex.databinding.FragmentEarningsBinding
import com.sante.priceindex.model.Earning
import com.sante.priceindex.repository.AppRepository
import com.sante.priceindex.utils.PrefManager
import com.sante.priceindex.viewmodel.MainViewModel
import com.sante.priceindex.viewmodel.ViewModelFactory

class EarningsFragment : Fragment() {
    private var _binding: FragmentEarningsBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: EarningAdapter

    private val viewModel: MainViewModel by viewModels {
        val database = AppDatabase.getDatabase(requireContext())
        val repository = AppRepository(database.appDao())
        val prefManager = PrefManager(requireContext())
        ViewModelFactory(repository, prefManager)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentEarningsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = EarningAdapter()
        binding.rvEarnings.layoutManager = LinearLayoutManager(requireContext())
        binding.rvEarnings.adapter = adapter

        viewModel.allEarnings.observe(viewLifecycleOwner) { earnings ->
            adapter.submitList(earnings)
        }

        binding.btnSaveEarning.setOnClickListener {
            val sales = binding.etDailySales.text.toString().toDoubleOrNull()
            val expenses = binding.etDailyExpenses.text.toString().toDoubleOrNull()

            if (sales != null && expenses != null) {
                val netProfit = sales - expenses

                val earning = Earning(
                    sales = sales,
                    expenses = expenses,
                    netProfit = netProfit,
                    date = System.currentTimeMillis()
                )
                viewModel.insertEarning(earning)
                Toast.makeText(requireContext(), "Saved Earnings", Toast.LENGTH_SHORT).show()
                binding.etDailySales.text?.clear()
                binding.etDailyExpenses.text?.clear()
            } else {
                Toast.makeText(requireContext(), "Enter valid sales and expenses", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
