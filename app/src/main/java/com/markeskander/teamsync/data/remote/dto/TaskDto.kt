package com.markeskander.teamsync.data.remote.dto
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

data class TaskDto(
    @DocumentId
    val id: String = "",
    val title: String = "",
    val description: String? = null,
    val projectId: String = "",
    val workspaceId: String = "",
    val assigneeId: String? = null,
    val creatorId: String = "",
    val status: String = "TODO", // TODO, IN_PROGRESS, REVIEW, DONE
    val priority: String = "MEDIUM", // LOW, MEDIUM, HIGH
    val dueDate: Timestamp? = null,
    val tags: List<String> = emptyList(),
    val attachmentUrls: List<String> = emptyList(),
    @ServerTimestamp
    val createdAt: Timestamp? = null,
    @ServerTimestamp
    val updatedAt: Timestamp? = null
)