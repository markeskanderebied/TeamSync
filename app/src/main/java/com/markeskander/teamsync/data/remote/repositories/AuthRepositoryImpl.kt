package com.markeskander.teamsync.data.remote.repositories

import com.google.firebase.auth.FirebaseAuth
import com.markeskander.teamsync.data.remote.dto.UserDto
import com.markeskander.teamsync.data.remote.firebase.FirebaseAuthDataSource
import com.markeskander.teamsync.data.remote.firebase.FirestoreDataSource
import com.markeskander.teamsync.domain.entities.User
import com.markeskander.teamsync.domain.repositories.AuthRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authDataSource: FirebaseAuthDataSource,
    private val firestoreDataSource: FirestoreDataSource,
    private val firebaseAuth: FirebaseAuth
) : AuthRepository {

    override suspend fun signUp(email: String, password: String, displayName: String): User {
        // 1. Create Firebase Auth user
        val firebaseUser = authDataSource.signUp(email, password, displayName)

        // 2. Create user document in Firestore
        val userDto = UserDto(
            id = firebaseUser.uid,
            email = email,
            displayName = displayName,
            avatarUrl = null,
            createdAt = null, // Firestore will set server timestamp
            isOnline = true
        )
        firestoreDataSource.createUser(firebaseUser.uid, userDto)

        // 3. Return domain User entity
        return User(
            id = firebaseUser.uid,
            email = email,
            displayName = displayName,
            avatarUrl = null,
            createdAt = System.currentTimeMillis(),
            isOnline = true
        )
    }

    override suspend fun signIn(email: String, password: String): User {
        // 1. Sign in with Firebase Auth
        val firebaseUser = authDataSource.signIn(email, password)

        // 2. Get user data from Firestore
        val userDto = firestoreDataSource.getUser(firebaseUser.uid)
            ?: throw Exception("User data not found")

        // 3. Update online status
        firestoreDataSource.updateUser(firebaseUser.uid, mapOf("isOnline" to true))

        // 4. Return domain User entity
        return User(
            id = userDto.id,
            email = userDto.email,
            displayName = userDto.displayName,
            avatarUrl = userDto.avatarUrl,
            createdAt = userDto.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
            isOnline = true
        )
    }

    override suspend fun signOut() {
        // 1. Update online status to false
        authDataSource.currentUser?.uid?.let { userId ->
            firestoreDataSource.updateUser(userId, mapOf("isOnline" to false))
        }

        // 2. Sign out from Firebase Auth
        authDataSource.signOut()
    }

    override suspend fun getCurrentUser(): User? {
        val firebaseUser = authDataSource.currentUser ?: return null

        val userDto = firestoreDataSource.getUser(firebaseUser.uid) ?: return null

        return User(
            id = userDto.id,
            email = userDto.email,
            displayName = userDto.displayName,
            avatarUrl = userDto.avatarUrl,
            createdAt = userDto.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
            isOnline = userDto.isOnline
        )
    }

    override fun isUserLoggedIn(): Boolean {
        return authDataSource.isUserLoggedIn
    }

    override suspend fun sendPasswordResetEmail(email: String) {
        authDataSource.sendPasswordResetEmail(email)
    }

    override fun observeAuthState(): Flow<User?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            val firebaseUser = auth.currentUser
            if (firebaseUser != null) {
                trySend(
                    User(
                        id = firebaseUser.uid,
                        email = firebaseUser.email ?: "",
                        displayName = firebaseUser.displayName ?: "",
                        avatarUrl = firebaseUser.photoUrl?.toString(),
                        createdAt = System.currentTimeMillis(),
                        isOnline = true
                    )
                )
            } else {
                trySend(null)
            }
        }

        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }
}