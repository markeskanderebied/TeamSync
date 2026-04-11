package com.markeskander.teamsync.data.repositories

import com.markeskander.teamsync.domain.entities.User
import com.markeskander.teamsync.domain.repositories.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    // private val localDataSource: UserDao,
    // private val remoteDataSource: UserApiService
) : UserRepository {

    override suspend fun getCurrentUser(): User? {
        // Implementation will come later
        return null
    }

    override suspend fun updateUser(user: User): User {
        // Implementation will come later
        return user
    }

    override fun observeUser(userId: String): Flow<User?> {
        // Implementation will come later
        return flowOf(null)
    }

    override suspend fun signOut() {
        // Implementation will come later
    }
}