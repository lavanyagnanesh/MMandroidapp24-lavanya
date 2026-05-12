package com.sante.priceindex.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.sante.priceindex.MainActivity
import com.sante.priceindex.R
import com.sante.priceindex.database.AppDatabase
import com.sante.priceindex.databinding.FragmentProfileBinding
import com.sante.priceindex.repository.AppRepository
import com.sante.priceindex.utils.PrefManager
import com.sante.priceindex.viewmodel.MainViewModel
import com.sante.priceindex.viewmodel.ViewModelFactory

class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by viewModels {
        val database = AppDatabase.getDatabase(requireContext())
        val repository = AppRepository(database.appDao())
        val prefManager = PrefManager(requireContext())
        ViewModelFactory(repository, prefManager)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val prefManager = PrefManager(requireContext())
        
        binding.tvUserName.text = prefManager.getVendorName()
        binding.cardSavings.setOnClickListener {
            findNavController().navigate(R.id.savingsFragment)
        }
        binding.cardSignOut.setOnClickListener { signOut(prefManager) }

        viewModel.allCalculations.observe(viewLifecycleOwner) { calculations ->
            val totalSavings = calculations.sumOf { it.profit }
            binding.tvSavingsSummary.text = if (calculations.isEmpty()) {
                "No saved calculations yet"
            } else {
                "Rs ${String.format("%.2f", totalSavings)} across ${calculations.size} saved items"
            }
        }
    }

    private fun signOut(prefManager: PrefManager) {
        prefManager.logout()
        val intent = Intent(requireContext(), MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        startActivity(intent)
        requireActivity().overridePendingTransition(0, 0)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
