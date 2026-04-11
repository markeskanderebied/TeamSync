package com.markeskander.teamsync.domain.entities

data class Project(
    val id: String,
    val workspaceId: String,
    val name: String,
    val description: String? = null,
    val color: String = "#6366F1", // Default indigo color
    val createdBy: String,
    val createdAt: Long,
    val taskCount: Int = 0
) : java.io.Serializable
