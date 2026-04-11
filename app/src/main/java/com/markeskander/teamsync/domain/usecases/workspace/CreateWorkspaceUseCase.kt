package com.markeskander.teamsync.domain.usecases.workspace

import com.markeskander.teamsync.domain.common.UseCase
import com.markeskander.teamsync.domain.entities.Workspace
import com.markeskander.teamsync.domain.repositories.WorkspaceRepository
import javax.inject.Inject

class CreateWorkspaceUseCase @Inject constructor(
    private val repository: WorkspaceRepository
) : UseCase<CreateWorkspaceUseCase.Params, Workspace>() {

    data class Params(
        val name: String,
        val description: String?,
        val userId: String
    )

    override suspend fun execute(parameters: Params): Workspace {
        if (parameters.name.isBlank()) {
            throw IllegalArgumentException("Workspace name cannot be empty")
        }
        if (parameters.name.length < 3) {
            throw IllegalArgumentException("Workspace name must be at least 3 characters")
        }

        return repository.createWorkspace(
            name = parameters.name.trim(),
            description = parameters.description?.trim(),
            userId = parameters.userId
        )
    }
}
