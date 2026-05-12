package com.sante.priceindex.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.sante.priceindex.MainActivity
import com.sante.priceindex.R
import com.sante.priceindex.databinding.FragmentSignInBinding
import com.sante.priceindex.utils.PrefManager

class SignInFragment : Fragment() {
    private var _binding: FragmentSignInBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSignInBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val prefManager = PrefManager(requireContext())

        binding.btnSignIn.setOnClickListener {
            binding.etPhone.error = null
            binding.etPassword.error = null

            val phone = binding.etPhone.editText?.text.toString().trim()
            val password = binding.etPassword.editText?.text.toString().trim()

            when {
                !prefManager.hasRegisteredUser() -> {
                    Toast.makeText(context, "Create an account first to sign in", Toast.LENGTH_SHORT).show()
                }
                phone.isBlank() -> {
                    binding.etPhone.error = "Enter your registered phone number"
                }
                password.isBlank() -> {
                    binding.etPassword.error = "Enter your password"
                }
                prefManager.validateCredentials(phone, password) && prefManager.loginRegisteredUser() -> {
                    binding.etPhone.editText?.setText("")
                    binding.etPassword.editText?.setText("")
                    val intent = Intent(requireContext(), MainActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    }
                    startActivity(intent)
                    requireActivity().overridePendingTransition(0, 0)
                }
                else -> {
                    binding.etPassword.error = "Phone number or password is incorrect"
                }
            }
        }

        if (prefManager.hasRegisteredUser()) {
            binding.tvAuthHint.text = "Use your registered number and password to continue."
        } else {
            binding.tvAuthHint.text = "Create an account first, then sign in securely."
        }

        binding.tvCreateAccount.setOnClickListener {
            findNavController().navigate(R.id.action_signInFragment_to_signUpFragment)
        }
    }

    override fun onResume() {
        super.onResume()

        val prefManager = PrefManager(requireContext())
        binding.tvAuthHint.text = if (prefManager.hasRegisteredUser()) {
            "Use your registered number and password to continue."
        } else {
            "Create an account first, then sign in securely."
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
