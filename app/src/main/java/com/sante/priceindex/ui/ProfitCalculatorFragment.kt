package com.sante.priceindex.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.sante.priceindex.database.AppDatabase
import com.sante.priceindex.databinding.FragmentProfitCalculatorBinding
import com.sante.priceindex.model.Calculation
import com.sante.priceindex.repository.AppRepository
import com.sante.priceindex.utils.CostPlusInput
import com.sante.priceindex.utils.CostPlusPricing
import com.sante.priceindex.utils.PrefManager
import com.sante.priceindex.viewmodel.MainViewModel
import com.sante.priceindex.viewmodel.ViewModelFactory

class ProfitCalculatorFragment : Fragment() {
    private var _binding: FragmentProfitCalculatorBinding? = null
    private val binding get() = _binding!!

    private var currentInvestment = 0.0
    private var currentProfit = 0.0

    private val viewModel: MainViewModel by viewModels {
        val database = AppDatabase.getDatabase(requireContext())
        val repository = AppRepository(database.appDao())
        val prefManager = PrefManager(requireContext())
        ViewModelFactory(repository, prefManager)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfitCalculatorBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnCalculate.setOnClickListener {
            calculate()
        }

        binding.btnReset.setOnClickListener {
            clearCalcFields()
            binding.cardResult.visibility = View.GONE
        }

        binding.btnSave.setOnClickListener {
            val name = binding.etProductName.text.toString()
            if (name.isNotEmpty() && currentInvestment > 0) {
                viewModel.insertCalculation(
                    Calculation(
                        productName = name,
                        investment = currentInvestment,
                        profit = currentProfit,
                        date = System.currentTimeMillis()
                    )
                )
                Toast.makeText(requireContext(), "Saved to Savings", Toast.LENGTH_SHORT).show()
                binding.cardResult.visibility = View.GONE
                clearCalcFields()
            } else {
                Toast.makeText(requireContext(), "Calculate a valid product first", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun calculate() {
        try {
            val buyingPrice = binding.etBuyingPrice.text.toString().toDoubleOrNull()
            val qty = binding.etQuantity.text.toString().toDoubleOrNull()
            val transport = binding.etTransport.text.toString().toDoubleOrNull() ?: 0.0
            val wastePercent = binding.etWaste.text.toString().toDoubleOrNull() ?: 0.0
            val profitPercent = binding.etProfitMargin.text.toString().toDoubleOrNull() ?: 0.0

            if (buyingPrice == null || buyingPrice <= 0.0 || qty == null || qty <= 0.0) {
                Toast.makeText(requireContext(), "Enter buying price and quantity", Toast.LENGTH_SHORT).show()
                return
            }

            val result = CostPlusPricing.calculate(
                CostPlusInput(
                    buyingPricePerKg = buyingPrice,
                    quantityKg = qty,
                    transportCost = transport,
                    wastePercent = wastePercent,
                    profitMarginPercent = profitPercent
                )
            )

            currentInvestment = result.totalInvestment
            currentProfit = result.targetProfit

            binding.tvTotalInv.text = "Total Investment: Rs ${String.format("%.2f", result.totalInvestment)}"
            binding.tvNetProfit.text = "Net Profit: Rs ${String.format("%.2f", result.targetProfit)}"
            binding.tvProfitPerKg.text = "Profit Per Kg: Rs ${String.format("%.2f", result.profitPerKg)}"
            binding.tvSuggestedPrice.text = "Suggested Price: Rs ${String.format("%.2f", result.suggestedPricePerKg)}/kg"
            
            binding.cardResult.visibility = View.VISIBLE
        } catch (e: IllegalArgumentException) {
            Toast.makeText(requireContext(), e.message ?: "Invalid Input", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Invalid Input", Toast.LENGTH_SHORT).show()
        }
    }

    private fun clearCalcFields() {
        binding.etProductName.text?.clear()
        binding.etBuyingPrice.text?.clear()
        binding.etQuantity.text?.clear()
        binding.etTransport.text?.clear()
        binding.etWaste.text?.clear()
        binding.etProfitMargin.text?.clear()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
