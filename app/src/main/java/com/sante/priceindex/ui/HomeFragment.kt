package com.sante.priceindex.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.sante.priceindex.databinding.FragmentHomeBinding
import com.sante.priceindex.utils.PrefManager

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val prefManager = PrefManager(requireContext())
        binding.tvWelcome.text = "Welcome, ${prefManager.getVendorName()}!"
        binding.tvHomeGuide.text = buildString {
            append("Use only four services from the bottom bar: Price Watch for today's Mandi prices, Profit Calc for cost-plus pricing, Price Board for a customer-facing digital slate, and Trends for simulated rise or fall signals.")
            if (prefManager.getShopName().isNotBlank()) {
                append(" These tools are tailored for ")
                append(prefManager.getShopName())
                append(".")
            }
        }
        binding.tvQuote.text = "\"Fair prices grow trust, and smart pricing grows profit.\""
        binding.tvMessage.text = "Micro-entrepreneurship starts with better daily decisions: know the Mandi rate, add transport and margin correctly, and show customers a clear fair-price board."
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
