package com.markeskander.teamsync.domain.usecases.workspace

import com.markeskander.teamsync.domain.entities.Workspace
import com.markeskander.teamsync.domain.repositories.WorkspaceRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetUserWorkspacesUseCase @Inject constructor(
    private val repository: WorkspaceRepository
) {
    operator fun invoke(userId: String): Flow<List<Workspace>> {
        return repository.observeUserWorkspaces(userId)
    }
}
