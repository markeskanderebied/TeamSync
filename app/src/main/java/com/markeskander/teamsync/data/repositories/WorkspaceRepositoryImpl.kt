// File: data/repositories/WorkspaceRepositoryImpl.kt
package com.markeskander.teamsync.data.repositories

import com.markeskander.teamsync.data.remote.firebase.FirestoreDataSource
import com.markeskander.teamsync.data.remote.dto.WorkspaceDto
import com.markeskander.teamsync.domain.entities.MemberRole
import com.markeskander.teamsync.domain.entities.Workspace
import com.markeskander.teamsync.domain.entities.WorkspaceMember
import com.markeskander.teamsync.domain.repositories.WorkspaceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkspaceRepositoryImpl @Inject constructor(
    private val firestoreDataSource: FirestoreDataSource
) : WorkspaceRepository {

    override suspend fun createWorkspace(
        name: String,
        description: String?,
        userId: String
    ): Workspace {
        // Generate unique invite code
        val inviteCode = generateInviteCode()

        val workspaceDto = WorkspaceDto(
            id = "", // Firestore will generate
            name = name,
            description = description,
            ownerId = userId,
            memberIds = listOf(userId), // Owner is automatically a member
            inviteCode = inviteCode,
            createdAt = null,
            updatedAt = null
        )

        val workspaceId = firestoreDataSource.createWorkspace(workspaceDto)

        return Workspace(
            id = workspaceId,
            name = name,
            description = description,
            ownerId = userId,
            memberIds = listOf(userId),
            inviteCode = inviteCode,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
    }

    override suspend fun joinWorkspace(inviteCode: String, userId: String): Workspace {
        // Validate input
        if (inviteCode.isBlank()) {
            throw IllegalArgumentException("Invite code cannot be empty")
        }
        
        if (userId.isBlank()) {
            throw IllegalArgumentException("User ID cannot be empty")
        }

        // Find workspace by invite code
        val workspaces = firestoreDataSource.getWorkspaceByInviteCode(inviteCode)

        if (workspaces.isEmpty()) {
            throw Exception("Invalid invite code. Please check the code and try again.")
        }

        val workspaceDto = workspaces.first()

        // Check if user is already a member
        if (workspaceDto.memberIds.contains(userId)) {
            // User is already a member, return the workspace
            return Workspace(
                id = workspaceDto.id,
                name = workspaceDto.name,
                description = workspaceDto.description,
                ownerId = workspaceDto.ownerId,
                memberIds = workspaceDto.memberIds,
                inviteCode = workspaceDto.inviteCode,
                createdAt = workspaceDto.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                updatedAt = workspaceDto.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
            )
        }

        // Add user to workspace
        try {
            firestoreDataSource.addMemberToWorkspace(workspaceDto.id, userId)
        } catch (e: Exception) {
            throw Exception("Failed to add user to workspace: ${e.message}")
        }

        return Workspace(
            id = workspaceDto.id,
            name = workspaceDto.name,
            description = workspaceDto.description,
            ownerId = workspaceDto.ownerId,
            memberIds = workspaceDto.memberIds + userId,
            inviteCode = workspaceDto.inviteCode,
            createdAt = workspaceDto.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
            updatedAt = workspaceDto.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
        )
    }

    override fun observeUserWorkspaces(userId: String): Flow<List<Workspace>> {
        return firestoreDataSource.observeUserWorkspaces(userId).map { dtoList ->
            dtoList.map { dto ->
                Workspace(
                    id = dto.id,
                    name = dto.name,
                    description = dto.description,
                    ownerId = dto.ownerId,
                    memberIds = dto.memberIds,
                    inviteCode = dto.inviteCode,
                    createdAt = dto.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                    updatedAt = dto.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
                )
            }
        }
    }

    override suspend fun getWorkspace(workspaceId: String): Workspace? {
        val dto = firestoreDataSource.getWorkspace(workspaceId) ?: return null

        return Workspace(
            id = dto.id,
            name = dto.name,
            description = dto.description,
            ownerId = dto.ownerId,
            memberIds = dto.memberIds,
            inviteCode = dto.inviteCode,
            createdAt = dto.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
            updatedAt = dto.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
        )
    }

    override suspend fun getWorkspaceMembers(workspaceId: String): List<WorkspaceMember> {
        val workspace = firestoreDataSource.getWorkspace(workspaceId)
            ?: throw Exception("Workspace not found")

        // Fetch user details for each member
        return workspace.memberIds.mapNotNull { userId ->
            val userDto = firestoreDataSource.getUser(userId)
            userDto?.let {
                WorkspaceMember(
                    userId = it.id,
                    workspaceId = workspaceId,
                    role = if (userId == workspace.ownerId) MemberRole.OWNER else MemberRole.MEMBER,
                    displayName = it.displayName,
                    email = it.email,
                    avatarUrl = it.avatarUrl,
                    joinedAt = it.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                )
            }
        }
    }

    override suspend fun getWorkspaceByInviteCode(inviteCode: String): Workspace? {
        val dtoList = firestoreDataSource.getWorkspaceByInviteCode(inviteCode)
        val dto = dtoList.firstOrNull() ?: return null

        return Workspace(
            id = dto.id,
            name = dto.name,
            description = dto.description,
            ownerId = dto.ownerId,
            memberIds = dto.memberIds,
            inviteCode = dto.inviteCode,
            createdAt = dto.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
            updatedAt = dto.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
        )
    }

    override suspend fun updateWorkspace(
        workspaceId: String,
        name: String,
        description: String?
    ) {
        val updates = mutableMapOf<String, Any>(
            "name" to name,
            "updatedAt" to com.google.firebase.Timestamp.now()
        )
        description?.let { updates["description"] = it }

        firestoreDataSource.updateWorkspace(workspaceId, updates)
    }

    override suspend fun updateMemberRole(
        workspaceId: String,
        userId: String,
        newRole: String
    ) {
        // This would require a separate collection for member roles
        // For now, we only have owner/member distinction
        // Implement when you add more complex permissions
        TODO("Implement member role updates in Phase 2")
    }

    override suspend fun regenerateInviteCode(workspaceId: String): String {
        val newInviteCode = generateInviteCode()
        firestoreDataSource.updateWorkspace(
            workspaceId,
            mapOf("inviteCode" to newInviteCode)
        )
        return newInviteCode
    }

    override suspend fun leaveWorkspace(workspaceId: String, userId: String) {
        val workspace = firestoreDataSource.getWorkspace(workspaceId)
            ?: throw Exception("Workspace not found")

        // Owner cannot leave (must transfer ownership or delete workspace)
        if (workspace.ownerId == userId) {
            throw Exception("Owner cannot leave workspace. Delete it or transfer ownership first.")
        }

        val updatedMembers = workspace.memberIds.filter { it != userId }
        firestoreDataSource.updateWorkspace(
            workspaceId,
            mapOf("memberIds" to updatedMembers)
        )
    }

    override suspend fun removeUserFromWorkspace(workspaceId: String, userId: String) {
        val workspace = firestoreDataSource.getWorkspace(workspaceId)
            ?: throw Exception("Workspace not found")

        val updatedMembers = workspace.memberIds.filter { it != userId }
        firestoreDataSource.updateWorkspace(
            workspaceId,
            mapOf("memberIds" to updatedMembers)
        )
    }

    override suspend fun deleteWorkspace(workspaceId: String) {
        firestoreDataSource.deleteWorkspace(workspaceId)
    }

    private fun generateInviteCode(): String {
        // Generate 6-character alphanumeric code
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        return (1..6)
            .map { chars.random() }
            .joinToString("")
    }
}