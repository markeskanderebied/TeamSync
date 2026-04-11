package com.markeskander.teamsync.domain.usecases.task

import com.markeskander.teamsync.domain.common.UseCase
import com.markeskander.teamsync.domain.entities.TaskStatus
import com.markeskander.teamsync.domain.repositories.TaskRepository
import javax.inject.Inject

class UpdateTaskStatusUseCase @Inject constructor(
    private val repository: TaskRepository
) : UseCase<UpdateTaskStatusUseCase.Params, Unit>() {

    data class Params(
        val workspaceId: String,
        val projectId: String,
        val taskId: String,
        val newStatus: TaskStatus
    )

    override suspend fun execute(parameters: Params) {
        repository.updateTaskStatus(
            workspaceId = parameters.workspaceId,
            projectId = parameters.projectId,
            taskId = parameters.taskId,
            newStatus = parameters.newStatus
        )
    }
}