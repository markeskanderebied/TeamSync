package com.markeskander.teamsync.domain.usecases.project

import com.markeskander.teamsync.domain.entities.Project
import com.markeskander.teamsync.domain.repositories.ProjectRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetWorkspaceProjectsUseCase @Inject constructor(
    private val repository: ProjectRepository
) {
    operator fun invoke(workspaceId: String): Flow<List<Project>> {
        return repository.observeWorkspaceProjects(workspaceId)
    }
}