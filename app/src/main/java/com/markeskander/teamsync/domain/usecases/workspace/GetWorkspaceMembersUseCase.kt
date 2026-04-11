package com.markeskander.teamsync.domain.usecases.workspace

import com.markeskander.teamsync.domain.common.UseCase
import com.markeskander.teamsync.domain.entities.WorkspaceMember
import com.markeskander.teamsync.domain.repositories.WorkspaceRepository
import javax.inject.Inject

class GetWorkspaceMembersUseCase @Inject constructor(
    private val repository: WorkspaceRepository
) : UseCase<String, List<WorkspaceMember>>() {

    override suspend fun execute(parameters: String): List<WorkspaceMember> {
        return repository.getWorkspaceMembers(parameters)
    }
}