package com.markeskander.teamsync.domain.usecases.auth

import com.markeskander.teamsync.domain.common.UseCase
import com.markeskander.teamsync.domain.entities.User
import com.markeskander.teamsync.domain.repositories.AuthRepository
import javax.inject.Inject

class SignInUseCase @Inject constructor(
    private val authRepository: AuthRepository
) : UseCase<SignInUseCase.Params, User>() {

    data class Params(
        val email: String,
        val password: String
    )

    override suspend fun execute(parameters: Params): User {
        // Validate inputs
        if (parameters.email.isBlank()) {
            throw IllegalArgumentException("Email cannot be empty")
        }
        if (parameters.password.isBlank()) {
            throw IllegalArgumentException("Password cannot be empty")
        }

        return authRepository.signIn(
            email = parameters.email.trim(),
            password = parameters.password
        )
    }
}