package com.markeskander.teamsync.domain.entities

data class User(
    val id: String,
    val email: String,
    val displayName: String,
    val avatarUrl: String? = null,
    val createdAt: Long,
    val isOnline: Boolean = false
)