package com.markeskander.teamsync.domain.entities


enum class TaskStatus {
    TODO,
    IN_PROGRESS,
    REVIEW,
    DONE
}

enum class TaskPriority {
    LOW,
    MEDIUM,
    HIGH
}


data class Task(
    val id: String,
    val title: String,
    val description: String? = null,
    val projectId: String,
    val workspaceId: String,
    val assigneeId: String? = null,
    val assigneeName: String? = null,
    val creatorId: String,
    val status: TaskStatus,
    val priority: TaskPriority,
    val dueDate: Long? = null,
    val tags: List<String> = emptyList(),
    val attachmentUrls: List<String> = emptyList(),
    val createdAt: Long,
    val updatedAt: Long
)