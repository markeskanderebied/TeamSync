// File: domain/usecases/task/UpdateTaskUseCase.kt
// ADD this new use case file

package com.markeskander.teamsync.domain.usecases.task

import com.markeskander.teamsync.domain.common.UseCase
import com.markeskander.teamsync.domain.entities.TaskPriority
import com.markeskander.teamsync.domain.repositories.TaskRepository
import javax.inject.Inject

class UpdateTaskUseCase @Inject constructor(
    private val repository: TaskRepository
) : UseCase<UpdateTaskUseCase.Params, Unit>() {

    data class Params(
        val workspaceId: String,
        val projectId: String,
        val taskId: String,
        val title: String,
        val description: String?,
        val priority: TaskPriority,
        val assigneeId: String?,
        val dueDate: Long?
    )

    override suspend fun execute(parameters: Params) {
        if (parameters.title.isBlank()) {
            throw IllegalArgumentException("Task title cannot be empty")
        }

        repository.updateTask(
            workspaceId = parameters.workspaceId,
            projectId = parameters.projectId,
            taskId = parameters.taskId,
            title = parameters.title.trim(),
            description = parameters.description?.trim(),
            priority = parameters.priority,
            assigneeId = parameters.assigneeId,
            dueDate = parameters.dueDate
        )
    }
}