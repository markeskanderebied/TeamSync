package com.markeskander.teamsync.domain.entities

data class Workspace(
    val id: String,
    val name: String,
    val description: String? = null,
    val ownerId: String,
    val memberIds: List<String>,
    val inviteCode: String,
    val createdAt: Long,
    val updatedAt: Long
) : java.io.Serializable {
    fun isMember(userId: String): Boolean = memberIds.contains(userId)
    fun isOwner(userId: String): Boolean = ownerId == userId
}