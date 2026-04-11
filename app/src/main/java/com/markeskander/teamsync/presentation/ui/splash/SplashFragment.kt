// File: presentation/ui/splash/SplashFragment.kt
package com.markeskander.teamsync.presentation.ui.splash

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.markeskander.teamsync.R
import com.markeskander.teamsync.databinding.FragmentSplashBinding
import com.markeskander.teamsync.presentation.ui.auth.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SplashFragment : Fragment() {

    private var _binding: FragmentSplashBinding? = null
    private val binding get() = _binding!!

    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSplashBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        checkAuthStatus()
    }

    private fun checkAuthStatus() {
        viewLifecycleOwner.lifecycleScope.launch {
            // Show splash for at least 1.5 seconds for smooth UX
            delay(1500)

            val isLoggedIn = authViewModel.state.value.isAuthenticated

            val navDirection = if (isLoggedIn) {
                R.id.action_splashFragment_to_homeFragment
            } else {
                R.id.action_splashFragment_to_loginFragment
            }

            findNavController().navigate(navDirection)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}



