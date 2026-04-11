package com.markeskander.teamsync.domain.repositories

import com.markeskander.teamsync.domain.entities.Workspace
import com.markeskander.teamsync.domain.entities.WorkspaceMember
import kotlinx.coroutines.flow.Flow

interface WorkspaceRepository {
    // Create & Join
    suspend fun createWorkspace(name: String, description: String?, userId: String): Workspace
    suspend fun joinWorkspace(inviteCode: String, userId: String): Workspace

    // Read
    fun observeUserWorkspaces(userId: String): Flow<List<Workspace>>
    suspend fun getWorkspace(workspaceId: String): Workspace?
    suspend fun getWorkspaceMembers(workspaceId: String): List<WorkspaceMember>
    suspend fun getWorkspaceByInviteCode(inviteCode: String): Workspace?

    // Update
    suspend fun updateWorkspace(workspaceId: String, name: String, description: String?)
    suspend fun updateMemberRole(workspaceId: String, userId: String, newRole: String)
    suspend fun regenerateInviteCode(workspaceId: String): String

    // Delete
    suspend fun leaveWorkspace(workspaceId: String, userId: String)
    suspend fun removeUserFromWorkspace(workspaceId: String, userId: String)
    suspend fun deleteWorkspace(workspaceId: String)
}
