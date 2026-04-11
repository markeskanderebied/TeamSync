package com.markeskander.teamsync.domain.usecases.project

import com.markeskander.teamsync.domain.common.UseCase
import com.markeskander.teamsync.domain.repositories.ProjectRepository
import javax.inject.Inject

class DeleteProjectUseCase @Inject constructor(
    private val repository: ProjectRepository
) : UseCase<DeleteProjectUseCase.Params, Unit>() {

    data class Params(
        val workspaceId: String,
        val projectId: String
    )

    override suspend fun execute(parameters: Params) {
        repository.deleteProject(
            workspaceId = parameters.workspaceId,
            projectId = parameters.projectId
        )
    }
}