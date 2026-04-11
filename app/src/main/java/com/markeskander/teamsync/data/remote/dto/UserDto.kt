package com.markeskander.teamsync.data.remote.dto

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

data class UserDto(
    @DocumentId
    val id: String = "",
    val email: String = "",
    val displayName: String = "",
    val avatarUrl: String? = null,
    @ServerTimestamp
    val createdAt: Timestamp? = null,
    val isOnline: Boolean = false
)