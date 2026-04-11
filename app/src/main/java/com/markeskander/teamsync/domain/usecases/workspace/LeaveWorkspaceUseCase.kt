package com.markeskander.teamsync.domain.usecases.workspace

import com.markeskander.teamsync.domain.common.UseCase
import com.markeskander.teamsync.domain.repositories.WorkspaceRepository
import javax.inject.Inject

class LeaveWorkspaceUseCase @Inject constructor(
    private val repository: WorkspaceRepository
) : UseCase<LeaveWorkspaceUseCase.Params, Unit>() {

    data class Params(
        val workspaceId: String,
        val userId: String
    )

    override suspend fun execute(parameters: Params) {
        repository.leaveWorkspace(
            workspaceId = parameters.workspaceId,
            userId = parameters.userId
        )
    }
}