package com.markeskander.teamsync.domain.usecases.task

import com.markeskander.teamsync.domain.common.UseCase
import com.markeskander.teamsync.domain.entities.Task
import com.markeskander.teamsync.domain.entities.TaskPriority
import com.markeskander.teamsync.domain.repositories.TaskRepository
import javax.inject.Inject

class CreateTaskUseCase @Inject constructor(
    private val repository: TaskRepository
) : UseCase<CreateTaskUseCase.Params, Task>() {

    data class Params(
        val workspaceId: String,
        val projectId: String,
        val title: String,
        val description: String?,
        val priority: TaskPriority,
        val assigneeId: String?,
        val dueDate: Long?,
        val creatorId: String
    )

    override suspend fun execute(parameters: Params): Task {
        if (parameters.title.isBlank()) {
            throw IllegalArgumentException("Task title cannot be empty")
        }

        return repository.createTask(
            workspaceId = parameters.workspaceId,
            projectId = parameters.projectId,
            title = parameters.title.trim(),
            description = parameters.description?.trim(),
            priority = parameters.priority,
            assigneeId = parameters.assigneeId,
            dueDate = parameters.dueDate,
            creatorId = parameters.creatorId
        )
    }
}