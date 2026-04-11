package com.markeskander.teamsync.presentation.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.markeskander.teamsync.R
import com.markeskander.teamsync.databinding.FragmentRegisterBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupListeners()
        observeState()
        observeEffects()
        clearErrorOnTextChange()
    }

    private fun setupListeners() {
        binding.apply {
            btnBack.setOnClickListener {
                findNavController().navigateUp()
            }

            btnRegister.setOnClickListener {
                if (validateInputs()) {
                    val email = etEmail.text.toString()
                    val password = etPassword.text.toString()
                    val displayName = etDisplayName.text.toString()
                    viewModel.onEvent(AuthEvent.SignUp(email, password, displayName))
                }
            }

            tvSignIn.setOnClickListener {
                findNavController().navigateUp()
            }
        }
    }

    private fun validateInputs(): Boolean {
        binding.apply {
            val displayName = etDisplayName.text.toString()
            val email = etEmail.text.toString()
            val password = etPassword.text.toString()
            val confirmPassword = etConfirmPassword.text.toString()

            // Clear previous errors
            tilDisplayName.error = null
            tilEmail.error = null
            tilPassword.error = null
            tilConfirmPassword.error = null

            // Display name validation
            if (displayName.isBlank()) {
                tilDisplayName.error = "Display name is required"
                etDisplayName.requestFocus()
                return false
            }

            if (displayName.length < 2) {
                tilDisplayName.error = "Name must be at least 2 characters"
                etDisplayName.requestFocus()
                return false
            }

            // Email validation
            if (email.isBlank()) {
                tilEmail.error = "Email is required"
                etEmail.requestFocus()
                return false
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                tilEmail.error = "Invalid email format"
                etEmail.requestFocus()
                return false
            }

            // Password validation
            if (password.isBlank()) {
                tilPassword.error = "Password is required"
                etPassword.requestFocus()
                return false
            }

            if (password.length < 6) {
                tilPassword.error = "Password must be at least 6 characters"
                etPassword.requestFocus()
                return false
            }

            // Confirm password validation
            if (confirmPassword.isBlank()) {
                tilConfirmPassword.error = "Please confirm your password"
                etConfirmPassword.requestFocus()
                return false
            }

            if (password != confirmPassword) {
                tilConfirmPassword.error = "Passwords do not match"
                etConfirmPassword.requestFocus()
                return false
            }

            // Terms checkbox validation
            if (!cbTerms.isChecked) {
                Toast.makeText(
                    requireContext(),
                    "Please agree to Terms of Service",
                    Toast.LENGTH_SHORT
                ).show()
                return false
            }

            return true
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    updateUI(state)
                }
            }
        }
    }

    private fun observeEffects() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.effect.collect { effect ->
                    when (effect) {
                        is AuthEffect.NavigateToHome -> {
                            findNavController().navigate(R.id.action_registerFragment_to_homeFragment)
                            viewModel.consumeEffect()
                        }
                        is AuthEffect.ShowToast -> {
                            Toast.makeText(requireContext(), effect.message, Toast.LENGTH_LONG).show()
                            viewModel.consumeEffect()
                        }
                        else -> {}
                    }
                }
            }
        }
    }

    private fun updateUI(state: AuthState) {
        binding.apply {
            // Loading state
            progressBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE
            btnRegister.isEnabled = !state.isLoading
            btnRegister.text = if (state.isLoading) "" else "Create Account"

            // Disable inputs while loading
            etDisplayName.isEnabled = !state.isLoading
            etEmail.isEnabled = !state.isLoading
            etPassword.isEnabled = !state.isLoading
            etConfirmPassword.isEnabled = !state.isLoading
            cbTerms.isEnabled = !state.isLoading

            // Error state
            if (state.error != null) {
                cvError.visibility = View.VISIBLE
                tvError.text = state.error
            } else {
                cvError.visibility = View.GONE
            }
        }
    }

    private fun clearErrorOnTextChange() {
        binding.apply {
            etDisplayName.addTextChangedListener {
                if (cvError.visibility == View.VISIBLE) {
                    viewModel.onEvent(AuthEvent.ClearError)
                }
            }
            etEmail.addTextChangedListener {
                if (cvError.visibility == View.VISIBLE) {
                    viewModel.onEvent(AuthEvent.ClearError)
                }
            }
            etPassword.addTextChangedListener {
                if (cvError.visibility == View.VISIBLE) {
                    viewModel.onEvent(AuthEvent.ClearError)
                }
            }
            etConfirmPassword.addTextChangedListener {
                if (cvError.visibility == View.VISIBLE) {
                    viewModel.onEvent(AuthEvent.ClearError)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}