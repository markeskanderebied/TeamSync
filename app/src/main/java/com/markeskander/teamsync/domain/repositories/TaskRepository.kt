package com.markeskander.teamsync.domain.repositories

import com.markeskander.teamsync.domain.entities.Task
import com.markeskander.teamsync.domain.entities.TaskStatus
import com.markeskander.teamsync.domain.entities.TaskPriority
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    // Create
    suspend fun createTask(
        workspaceId: String,
        projectId: String,
        title: String,
        description: String?,
        priority: TaskPriority,
        assigneeId: String?,
        dueDate: Long?,
        creatorId: String
    ): Task

    // Read
    fun observeProjectTasks(workspaceId: String, projectId: String): Flow<List<Task>>
    suspend fun getTask(workspaceId: String, projectId: String, taskId: String): Task?

    // Update
    suspend fun updateTaskStatus(
        workspaceId: String,
        projectId: String,
        taskId: String,
        newStatus: TaskStatus
    )

    suspend fun updateTask(
        workspaceId: String,
        projectId: String,
        taskId: String,
        title: String,
        description: String?,
        priority: TaskPriority,
        assigneeId: String?,
        dueDate: Long?
    )

    suspend fun assignTask(
        workspaceId: String,
        projectId: String,
        taskId: String,
        assigneeId: String
    )

    // Delete
    suspend fun deleteTask(workspaceId: String, projectId: String, taskId: String)
}
