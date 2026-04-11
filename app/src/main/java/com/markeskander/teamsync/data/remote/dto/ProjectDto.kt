package com.markeskander.teamsync.data.remote.dto
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

data class ProjectDto(
    @DocumentId
    val id: String = "",
    val workspaceId: String = "",
    val name: String = "",
    val description: String? = null,
    val color: String = "#6366F1",
    val createdBy: String = "",
    @ServerTimestamp
    val createdAt: Timestamp? = null
)