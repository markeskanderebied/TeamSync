package com.markeskander.teamsync.domain.usecases.auth

import com.markeskander.teamsync.domain.common.UseCase
import com.markeskander.teamsync.domain.entities.User
import com.markeskander.teamsync.domain.repositories.AuthRepository
import javax.inject.Inject

class SignUpUseCase @Inject constructor(
    private val authRepository: AuthRepository
) : UseCase<SignUpUseCase.Params, User>() {

    data class Params(
        val email: String,
        val password: String,
        val displayName: String
    )

    override suspend fun execute(parameters: Params): User {
        // Validate inputs
        if (parameters.email.isBlank()) {
            throw IllegalArgumentException("Email cannot be empty")
        }
        if (parameters.password.length < 6) {
            throw IllegalArgumentException("Password must be at least 6 characters")
        }
        if (parameters.displayName.isBlank()) {
            throw IllegalArgumentException("Display name cannot be empty")
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(parameters.email).matches()) {
            throw IllegalArgumentException("Invalid email format")
        }

        return authRepository.signUp(
            email = parameters.email.trim(),
            password = parameters.password,
            displayName = parameters.displayName.trim()
        )
    }
}