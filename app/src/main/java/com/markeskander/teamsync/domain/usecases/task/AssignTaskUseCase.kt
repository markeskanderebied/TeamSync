package com.markeskander.teamsync.domain.usecases.task

import com.markeskander.teamsync.domain.common.UseCase
import com.markeskander.teamsync.domain.repositories.TaskRepository
import javax.inject.Inject

class AssignTaskUseCase @Inject constructor(
    private val repository: TaskRepository
) : UseCase<AssignTaskUseCase.Params, Unit>() {

    data class Params(
        val workspaceId: String,
        val projectId: String,
        val taskId: String,
        val assigneeId: String
    )

    override suspend fun execute(parameters: Params) {
        repository.assignTask(
            workspaceId = parameters.workspaceId,
            projectId = parameters.projectId,
            taskId = parameters.taskId,
            assigneeId = parameters.assigneeId
        )
    }
}