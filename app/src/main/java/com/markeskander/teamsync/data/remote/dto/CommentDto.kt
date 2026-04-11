package com.markeskander.teamsync.data.remote.dto
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

data class CommentDto(
    @DocumentId
    val id: String = "",
    val taskId: String = "",
    val userId: String = "",
    val text: String = "",
    val mentions: List<String> = emptyList(),
    @ServerTimestamp
    val createdAt: Timestamp? = null
)