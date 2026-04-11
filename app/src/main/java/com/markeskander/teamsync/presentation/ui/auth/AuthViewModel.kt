// File: presentation/ui/auth/AuthViewModel.kt
package com.markeskander.teamsync.presentation.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.markeskander.teamsync.domain.common.Resource
import com.markeskander.teamsync.domain.entities.User
import com.markeskander.teamsync.domain.usecases.auth.IsUserLoggedInUseCase
import com.markeskander.teamsync.domain.usecases.auth.SendPasswordResetUseCase
import com.markeskander.teamsync.domain.usecases.auth.SignInUseCase
import com.markeskander.teamsync.domain.usecases.auth.SignUpUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// ===== MVI STATE =====
data class AuthState(
    val isLoading: Boolean = false,
    val user: User? = null,
    val error: String? = null,
    val isAuthenticated: Boolean = false,
    val passwordResetEmailSent: Boolean = false
)

// ===== MVI EVENTS (User Actions) =====
sealed class AuthEvent {
    data class SignIn(val email: String, val password: String) : AuthEvent()
    data class SignUp(val email: String, val password: String, val displayName: String) : AuthEvent()
    data class SendPasswordReset(val email: String) : AuthEvent()
    object ClearError : AuthEvent()
    object CheckAuthStatus : AuthEvent()
}

// ===== MVI SIDE EFFECTS (One-time events) =====
sealed class AuthEffect {
    object NavigateToHome : AuthEffect()
    object NavigateToLogin : AuthEffect()
    data class ShowToast(val message: String) : AuthEffect()
}

// ===== VIEWMODEL =====
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val signInUseCase: SignInUseCase,
    private val signUpUseCase: SignUpUseCase,
    private val sendPasswordResetUseCase: SendPasswordResetUseCase,
    private val isUserLoggedInUseCase: IsUserLoggedInUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    private val _effect = MutableStateFlow<AuthEffect?>(null)
    val effect: StateFlow<AuthEffect?> = _effect.asStateFlow()

    init {
        checkAuthStatus()
    }

    fun onEvent(event: AuthEvent) {
        when (event) {
            is AuthEvent.SignIn -> signIn(event.email, event.password)
            is AuthEvent.SignUp -> signUp(event.email, event.password, event.displayName)
            is AuthEvent.SendPasswordReset -> sendPasswordReset(event.email)
            is AuthEvent.ClearError -> clearError()
            is AuthEvent.CheckAuthStatus -> checkAuthStatus()
        }
    }

    private fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)

            when (val result = signInUseCase(SignInUseCase.Params(email, password))) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        user = result.data,
                        isAuthenticated = true,
                        error = null
                    )
                    _effect.value = AuthEffect.NavigateToHome
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = result.message ?: "Sign in failed"
                    )
                }
                is Resource.Loading -> {
                    // Already handled
                }
            }
        }
    }

    private fun signUp(email: String, password: String, displayName: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)

            when (val result = signUpUseCase(
                SignUpUseCase.Params(email, password, displayName)
            )) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        user = result.data,
                        isAuthenticated = true,
                        error = null
                    )
                    _effect.value = AuthEffect.ShowToast(
                        "Account created! Please verify your email."
                    )
                    _effect.value = AuthEffect.NavigateToHome
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = result.message ?: "Sign up failed"
                    )
                }
                is Resource.Loading -> {
                    // Already handled
                }
            }
        }
    }

    private fun sendPasswordReset(email: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)

            when (val result = sendPasswordResetUseCase(email)) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        passwordResetEmailSent = true,
                        error = null
                    )
                    _effect.value = AuthEffect.ShowToast(
                        "Password reset email sent! Check your inbox."
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = result.message ?: "Failed to send reset email"
                    )
                }
                is Resource.Loading -> {
                    // Already handled
                }
            }
        }
    }

    private fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    private fun checkAuthStatus() {
        val isLoggedIn = isUserLoggedInUseCase()
        _state.value = _state.value.copy(isAuthenticated = isLoggedIn)
    }

    fun consumeEffect() {
        _effect.value = null
    }
}