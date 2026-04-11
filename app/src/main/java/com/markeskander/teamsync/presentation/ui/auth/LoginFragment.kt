package com.markeskander.teamsync.presentation.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.markeskander.teamsync.R
import com.markeskander.teamsync.databinding.FragmentLoginBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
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
            btnLogin.setOnClickListener {
                val email = etEmail.text.toString()
                val password = etPassword.text.toString()
                viewModel.onEvent(AuthEvent.SignIn(email, password))
            }

            tvSignUp.setOnClickListener {
                findNavController().navigate(R.id.action_loginFragment_to_registerFragment)
            }

            tvForgotPassword.setOnClickListener {
                val email = etEmail.text.toString()
                if (email.isBlank()) {
                    tilEmail.error = "Enter your email first"
                } else {
                    showPasswordResetDialog(email)
                }
            }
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
                            findNavController().navigate(R.id.action_loginFragment_to_homeFragment)
                            viewModel.consumeEffect()
                        }
                        is AuthEffect.ShowToast -> {
                            Toast.makeText(requireContext(), effect.message, Toast.LENGTH_SHORT).show()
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
            btnLogin.isEnabled = !state.isLoading
            btnLogin.text = if (state.isLoading) "" else "Sign In"

            // Error state
            if (state.error != null) {
                cvError.visibility = View.VISIBLE
                tvError.text = state.error
                tilEmail.error = " "
                tilPassword.error = " "
            } else {
                cvError.visibility = View.GONE
                tilEmail.error = null
                tilPassword.error = null
            }
        }
    }

    private fun clearErrorOnTextChange() {
        binding.apply {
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
        }
    }

    private fun showPasswordResetDialog(email: String) {
        AlertDialog.Builder(requireContext())
            .setTitle("Reset Password")
            .setMessage("Send password reset email to $email?")
            .setPositiveButton("Send") { _, _ ->
                viewModel.onEvent(AuthEvent.SendPasswordReset(email))
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}