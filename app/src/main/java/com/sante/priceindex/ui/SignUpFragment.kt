package com.sante.priceindex.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.sante.priceindex.R
import com.sante.priceindex.databinding.FragmentSignUpBinding
import com.sante.priceindex.utils.PrefManager

class SignUpFragment : Fragment() {
    private var _binding: FragmentSignUpBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSignUpBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val prefManager = PrefManager(requireContext())

        binding.btnSignUp.setOnClickListener {
            binding.etName.error = null
            binding.etPhone.error = null
            binding.etPassword.error = null

            val name = binding.etName.editText?.text.toString().trim()
            val phone = binding.etPhone.editText?.text.toString().trim()
            val password = binding.etPassword.editText?.text.toString().trim()

            when {
                name.length < 3 -> binding.etName.error = "Enter at least 3 letters"
                phone.length < 10 -> binding.etPhone.error = "Enter a valid phone number"
                password.length < 8 -> binding.etPassword.error = "Use at least 8 characters"
                !password.any(Char::isUpperCase) -> binding.etPassword.error = "Add one uppercase letter"
                !password.any(Char::isLowerCase) -> binding.etPassword.error = "Add one lowercase letter"
                !password.any(Char::isDigit) -> binding.etPassword.error = "Add one number"
                else -> {
                    prefManager.registerUser(
                        name = name,
                        phone = phone,
                        password = password,
                        shopName = "$name Market"
                    )
                    Toast.makeText(context, "Account created. Please sign in.", Toast.LENGTH_SHORT).show()
                    findNavController().navigateUp()
                }
            }
        }

        binding.tvSignIn.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
