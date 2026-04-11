package com.markeskander.teamsync.data.repositories

import com.markeskander.teamsync.data.remote.firebase.FirestoreDataSource
import com.markeskander.teamsync.data.remote.dto.ProjectDto
import com.markeskander.teamsync.domain.entities.Project
import com.markeskander.teamsync.domain.repositories.ProjectRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProjectRepositoryImpl @Inject constructor(
    private val firestoreDataSource: FirestoreDataSource
) : ProjectRepository {

    override suspend fun createProject(
        workspaceId: String,
        name: String,
        description: String?,
        color: String,
        userId: String
    ): Project {
        val projectDto = ProjectDto(
            id = "", // Firestore will generate
            workspaceId = workspaceId,
            name = name,
            description = description,
            color = color,
            createdBy = userId,
            createdAt = null
        )

        val projectId = firestoreDataSource.createProject(workspaceId, projectDto)

        return Project(
            id = projectId,
            workspaceId = workspaceId,
            name = name,
            description = description,
            color = color,
            createdBy = userId,
            createdAt = System.currentTimeMillis(),
            taskCount = 0
        )
    }

    override fun observeWorkspaceProjects(workspaceId: String): Flow<List<Project>> {
        return firestoreDataSource.observeWorkspaceProjects(workspaceId).map { dtoList ->
            dtoList.map { dto ->
                Project(
                    id = dto.id,
                    workspaceId = dto.workspaceId,
                    name = dto.name,
                    description = dto.description,
                    color = dto.color,
                    createdBy = dto.createdBy,
                    createdAt = dto.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                    taskCount = 0 // TODO: Count tasks when we implement tasks
                )
            }
        }
    }

    override suspend fun getProject(workspaceId: String, projectId: String): Project? {
        val dto = firestoreDataSource.getProject(workspaceId, projectId) ?: return null

        return Project(
            id = dto.id,
            workspaceId = dto.workspaceId,
            name = dto.name,
            description = dto.description,
            color = dto.color,
            createdBy = dto.createdBy,
            createdAt = dto.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
            taskCount = 0
        )
    }

    override suspend fun updateProject(
        workspaceId: String,
        projectId: String,
        name: String,
        description: String?,
        color: String
    ) {
        val updates = mutableMapOf<String, Any>(
            "name" to name,
            "color" to color
        )
        description?.let { updates["description"] = it }

        firestoreDataSource.updateProject(workspaceId, projectId, updates)
    }

    override suspend fun deleteProject(workspaceId: String, projectId: String) {
        firestoreDataSource.deleteProject(workspaceId, projectId)
    }
}