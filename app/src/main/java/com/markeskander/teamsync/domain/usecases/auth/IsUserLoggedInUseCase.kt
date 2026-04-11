package com.markeskander.teamsync.domain.usecases.auth

import com.markeskander.teamsync.domain.repositories.AuthRepository
import javax.inject.Inject

class IsUserLoggedInUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    // This one doesn't extend UseCase because it's synchronous
    operator fun invoke(): Boolean {
        return authRepository.isUserLoggedIn()
    }
}