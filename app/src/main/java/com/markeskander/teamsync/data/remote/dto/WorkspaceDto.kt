package com.markeskander.teamsync.data.remote.dto

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

data class WorkspaceDto(
    @DocumentId
    val id: String = "",
    val name: String = "",
    val description: String? = null,
    val ownerId: String = "",
    val memberIds: List<String> = emptyList(),
    val inviteCode: String = "",
    @ServerTimestamp
    val createdAt: Timestamp? = null,
    @ServerTimestamp
    val updatedAt: Timestamp? = null
)
