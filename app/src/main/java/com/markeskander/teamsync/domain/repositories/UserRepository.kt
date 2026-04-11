package com.markeskander.teamsync.domain.repositories


import com.markeskander.teamsync.domain.entities.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    suspend fun getCurrentUser(): User?
    suspend fun updateUser(user: User): User
    fun observeUser(userId: String): Flow<User?>
    suspend fun signOut()
}
