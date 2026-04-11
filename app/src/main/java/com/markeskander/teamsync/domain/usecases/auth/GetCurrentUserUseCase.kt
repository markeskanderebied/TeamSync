package com.markeskander.teamsync.domain.usecases.auth

import com.markeskander.teamsync.domain.common.UseCase
import com.markeskander.teamsync.domain.entities.User
import com.markeskander.teamsync.domain.repositories.AuthRepository
import javax.inject.Inject

class GetCurrentUserUseCase @Inject constructor(
    private val authRepository: AuthRepository
) : UseCase<Unit, User?>() {

    override suspend fun execute(parameters: Unit): User? {
        return authRepository.getCurrentUser()
    }
}