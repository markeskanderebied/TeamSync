package com.markeskander.teamsync.domain.repositories

import com.markeskander.teamsync.domain.entities.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun signUp(email: String, password: String, displayName: String): User
    suspend fun signIn(email: String, password: String): User
    suspend fun signOut()
    suspend fun getCurrentUser(): User?
    fun isUserLoggedIn(): Boolean
    suspend fun sendPasswordResetEmail(email: String)
    fun observeAuthState(): Flow<User?>
}