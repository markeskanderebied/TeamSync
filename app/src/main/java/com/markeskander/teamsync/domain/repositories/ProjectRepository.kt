package com.markeskander.teamsync.domain.repositories

import com.markeskander.teamsync.domain.entities.Project
import kotlinx.coroutines.flow.Flow

interface ProjectRepository {
    // Create
    suspend fun createProject(
        workspaceId: String,
        name: String,
        description: String?,
        color: String,
        userId: String
    ): Project

    // Read
    fun observeWorkspaceProjects(workspaceId: String): Flow<List<Project>>
    suspend fun getProject(workspaceId: String, projectId: String): Project?

    // Update
    suspend fun updateProject(
        workspaceId: String,
        projectId: String,
        name: String,
        description: String?,
        color: String
    )

    // Delete
    suspend fun deleteProject(workspaceId: String, projectId: String)
}