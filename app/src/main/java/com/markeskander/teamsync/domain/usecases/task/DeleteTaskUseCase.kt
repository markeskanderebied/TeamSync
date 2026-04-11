package com.markeskander.teamsync.domain.usecases.task

import com.markeskander.teamsync.domain.common.UseCase
import com.markeskander.teamsync.domain.repositories.TaskRepository
import javax.inject.Inject

class DeleteTaskUseCase @Inject constructor(
    private val repository: TaskRepository
) : UseCase<DeleteTaskUseCase.Params, Unit>() {

    data class Params(
        val workspaceId: String,
        val projectId: String,
        val taskId: String
    )

    override suspend fun execute(parameters: Params) {
        repository.deleteTask(
            workspaceId = parameters.workspaceId,
            projectId = parameters.projectId,
            taskId = parameters.taskId
        )
    }
}