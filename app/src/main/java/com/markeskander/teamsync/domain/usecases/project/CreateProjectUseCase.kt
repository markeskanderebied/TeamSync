package com.markeskander.teamsync.domain.usecases.project

import com.markeskander.teamsync.domain.common.UseCase
import com.markeskander.teamsync.domain.entities.Project
import com.markeskander.teamsync.domain.repositories.ProjectRepository
import javax.inject.Inject

class CreateProjectUseCase @Inject constructor(
    private val repository: ProjectRepository
) : UseCase<CreateProjectUseCase.Params, Project>() {

    data class Params(
        val workspaceId: String,
        val name: String,
        val description: String?,
        val color: String,
        val userId: String
    )

    override suspend fun execute(parameters: Params): Project {
        if (parameters.name.isBlank()) {
            throw IllegalArgumentException("Project name cannot be empty")
        }
        if (parameters.name.length < 2) {
            throw IllegalArgumentException("Project name must be at least 2 characters")
        }

        return repository.createProject(
            workspaceId = parameters.workspaceId,
            name = parameters.name.trim(),
            description = parameters.description?.trim(),
            color = parameters.color,
            userId = parameters.userId
        )
    }
}