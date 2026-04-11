package com.markeskander.teamsync.data.repositories

import com.markeskander.teamsync.data.remote.firebase.FirestoreDataSource
import com.markeskander.teamsync.data.remote.dto.TaskDto
import com.markeskander.teamsync.domain.entities.Task
import com.markeskander.teamsync.domain.entities.TaskPriority
import com.markeskander.teamsync.domain.entities.TaskStatus
import com.markeskander.teamsync.domain.repositories.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepositoryImpl @Inject constructor(
    private val firestoreDataSource: FirestoreDataSource
) : TaskRepository {

    override suspend fun createTask(
        workspaceId: String,
        projectId: String,
        title: String,
        description: String?,
        priority: TaskPriority,
        assigneeId: String?,
        dueDate: Long?,
        creatorId: String
    ): Task {
        val taskDto = TaskDto(
            id = "",
            title = title,
            description = description,
            projectId = projectId,
            workspaceId = workspaceId,
            assigneeId = assigneeId,
            creatorId = creatorId,
            status = TaskStatus.TODO.name,
            priority = priority.name,
            dueDate = dueDate?.let { com.google.firebase.Timestamp(java.util.Date(it)) },
            tags = emptyList(),
            attachmentUrls = emptyList(),
            createdAt = null,
            updatedAt = null
        )

        val taskId = firestoreDataSource.createTask(workspaceId, projectId, taskDto)

        // Get assignee name if assigned
        val assigneeName = assigneeId?.let {
            firestoreDataSource.getUser(it)?.displayName
        }

        return Task(
            id = taskId,
            title = title,
            description = description,
            projectId = projectId,
            workspaceId = workspaceId,
            assigneeId = assigneeId,
            assigneeName = assigneeName,
            creatorId = creatorId,
            status = TaskStatus.TODO,
            priority = priority,
            dueDate = dueDate,
            tags = emptyList(),
            attachmentUrls = emptyList(),
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
    }

    override fun observeProjectTasks(workspaceId: String, projectId: String): Flow<List<Task>> {
        return firestoreDataSource.observeProjectTasks(workspaceId, projectId).map { dtoList ->
            dtoList.map { dto -> dto.toDomain() }
        }
    }

    override suspend fun getTask(
        workspaceId: String,
        projectId: String,
        taskId: String
    ): Task? {
        val dto = firestoreDataSource.getTask(workspaceId, projectId, taskId) ?: return null
        return dto.toDomain()
    }

    override suspend fun updateTaskStatus(
        workspaceId: String,
        projectId: String,
        taskId: String,
        newStatus: TaskStatus
    ) {
        firestoreDataSource.updateTask(
            workspaceId = workspaceId,
            projectId = projectId,
            taskId = taskId,
            updates = mapOf("status" to newStatus.name)
        )
    }

    override suspend fun updateTask(
        workspaceId: String,
        projectId: String,
        taskId: String,
        title: String,
        description: String?,
        priority: TaskPriority,
        assigneeId: String?,
        dueDate: Long?
    ) {
        val updates = mutableMapOf<String, Any>(
            "title" to title,
            "priority" to priority.name
        )

        description?.let { updates["description"] = it }
        assigneeId?.let { updates["assigneeId"] = it }
        dueDate?.let {
            updates["dueDate"] = com.google.firebase.Timestamp(java.util.Date(it))
        }

        firestoreDataSource.updateTask(workspaceId, projectId, taskId, updates)
    }

    override suspend fun assignTask(
        workspaceId: String,
        projectId: String,
        taskId: String,
        assigneeId: String
    ) {
        firestoreDataSource.updateTask(
            workspaceId = workspaceId,
            projectId = projectId,
            taskId = taskId,
            updates = mapOf("assigneeId" to assigneeId)
        )
    }

    override suspend fun deleteTask(
        workspaceId: String,
        projectId: String,
        taskId: String
    ) {
        firestoreDataSource.deleteTask(workspaceId, projectId, taskId)
    }

    // Helper function to convert DTO to Domain
    private suspend fun TaskDto.toDomain(): Task {
        val assigneeName = assigneeId?.let {
            firestoreDataSource.getUser(it)?.displayName
        }

        return Task(
            id = id,
            title = title,
            description = description,
            projectId = projectId,
            workspaceId = workspaceId,
            assigneeId = assigneeId,
            assigneeName = assigneeName,
            creatorId = creatorId,
            status = TaskStatus.valueOf(status),
            priority = TaskPriority.valueOf(priority),
            dueDate = dueDate?.toDate()?.time,
            tags = tags,
            attachmentUrls = attachmentUrls,
            createdAt = createdAt?.toDate()?.time ?: System.currentTimeMillis(),
            updatedAt = updatedAt?.toDate()?.time ?: System.currentTimeMillis()
        )
    }
}