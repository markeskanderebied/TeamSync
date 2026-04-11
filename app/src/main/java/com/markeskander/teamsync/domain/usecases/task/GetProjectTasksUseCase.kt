package com.markeskander.teamsync.domain.usecases.task

import com.markeskander.teamsync.domain.entities.Task
import com.markeskander.teamsync.domain.repositories.TaskRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetProjectTasksUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    data class Params(
        val workspaceId: String,
        val projectId: String
    )

    operator fun invoke(params: Params): Flow<List<Task>> {
        return repository.observeProjectTasks(params.workspaceId, params.projectId)
    }
}
