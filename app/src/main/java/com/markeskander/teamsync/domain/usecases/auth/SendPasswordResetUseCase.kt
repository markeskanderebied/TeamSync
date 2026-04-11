package com.markeskander.teamsync.domain.usecases.auth

import com.markeskander.teamsync.domain.common.UseCase
import com.markeskander.teamsync.domain.repositories.AuthRepository
import javax.inject.Inject

class SendPasswordResetUseCase @Inject constructor(
    private val authRepository: AuthRepository
) : UseCase<String, Unit>() {

    override suspend fun execute(parameters: String) {
        if (parameters.isBlank()) {
            throw IllegalArgumentException("Email cannot be empty")
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(parameters).matches()) {
            throw IllegalArgumentException("Invalid email format")
        }

        authRepository.sendPasswordResetEmail(parameters.trim())
    }
}