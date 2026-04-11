package com.markeskander.teamsync.domain.usecases.auth

import com.markeskander.teamsync.domain.common.UseCase
import com.markeskander.teamsync.domain.repositories.AuthRepository
import javax.inject.Inject

class SignOutUseCase @Inject constructor(
    private val authRepository: AuthRepository
) : UseCase<Unit, Unit>() {

    override suspend fun execute(parameters: Unit) {
        authRepository.signOut()
    }
}