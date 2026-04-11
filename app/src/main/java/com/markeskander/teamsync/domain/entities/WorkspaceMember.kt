package com.markeskander.teamsync.domain.entities



data class WorkspaceMember(
    val userId: String,
    val workspaceId: String,
    val role: MemberRole,
    val displayName: String,
    val email: String,
    val avatarUrl: String? = null,
    val joinedAt: Long
)
