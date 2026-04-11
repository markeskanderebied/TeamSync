package com.markeskander.teamsync.domain.usecases.workspace

import com.markeskander.teamsync.domain.common.UseCase
import com.markeskander.teamsync.domain.entities.Workspace
import com.markeskander.teamsync.domain.repositories.WorkspaceRepository
import javax.inject.Inject

class JoinWorkspaceUseCase @Inject constructor(
    private val repository: WorkspaceRepository
) : UseCase<JoinWorkspaceUseCase.Params, Workspace>() {

    data class Params(
        val inviteCode: String,
        val userId: String
    )

    override suspend fun execute(parameters: Params): Workspace {
        if (parameters.inviteCode.isBlank()) {
            throw IllegalArgumentException("Invite code cannot be empty")
        }

        // Try both uppercase and original case to handle case sensitivity issues
        val trimmedCode = parameters.inviteCode.trim()
        return try {
            repository.joinWorkspace(
                inviteCode = trimmedCode.uppercase(),
                userId = parameters.userId
            )
        } catch (e: Exception) {
            // If uppercase fails, try original case
            repository.joinWorkspace(
                inviteCode = trimmedCode,
                userId = parameters.userId
            )
        }
    }
}
