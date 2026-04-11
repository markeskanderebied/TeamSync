package com.markeskander.teamsync.data.remote.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.markeskander.teamsync.data.remote.dto.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {

    // Collections
    private val usersCollection = firestore.collection("users")
    private val workspacesCollection = firestore.collection("workspaces")

    // USER OPERATIONS
    suspend fun createUser(userId: String, userDto: UserDto) {
        usersCollection.document(userId).set(userDto).await()
    }

    suspend fun getUser(userId: String): UserDto? {
        return usersCollection.document(userId)
            .get()
            .await()
            .toObject(UserDto::class.java)
    }

    fun observeUser(userId: String): Flow<UserDto?> = callbackFlow {
        val listener = usersCollection.document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                trySend(snapshot?.toObject(UserDto::class.java))
            }
        awaitClose { listener.remove() }
    }

    suspend fun updateUser(userId: String, updates: Map<String, Any>) {
        usersCollection.document(userId).update(updates).await()
    }

    // WORKSPACE OPERATIONS
    suspend fun createWorkspace(workspaceDto: WorkspaceDto): String {
        val docRef = workspacesCollection.add(workspaceDto).await()
        return docRef.id
    }

    suspend fun getWorkspace(workspaceId: String): WorkspaceDto? {
        return workspacesCollection.document(workspaceId)
            .get()
            .await()
            .toObject(WorkspaceDto::class.java)
    }

    fun observeUserWorkspaces(userId: String): Flow<List<WorkspaceDto>> = callbackFlow {
        val listener = workspacesCollection
            .whereArrayContains("memberIds", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val workspaces = snapshot?.toObjects(WorkspaceDto::class.java) ?: emptyList()
                trySend(workspaces)
            }
        awaitClose { listener.remove() }
    }

    suspend fun addMemberToWorkspace(workspaceId: String, userId: String) {
        val workspace = getWorkspace(workspaceId) ?: throw Exception("Workspace not found")
        val updatedMembers = workspace.memberIds + userId
        workspacesCollection.document(workspaceId)
            .update("memberIds", updatedMembers)
            .await()
    }

/*    // TASK OPERATIONS
    suspend fun createTask(workspaceId: String, projectId: String, taskDto: TaskDto): String {
        val docRef = workspacesCollection
            .document(workspaceId)
            .collection("projects")
            .document(projectId)
            .collection("tasks")
            .add(taskDto)
            .await()
        return docRef.id
    }

    fun observeProjectTasks(workspaceId: String, projectId: String): Flow<List<TaskDto>> = callbackFlow {
        val listener = workspacesCollection
            .document(workspaceId)
            .collection("projects")
            .document(projectId)
            .collection("tasks")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val tasks = snapshot?.toObjects(TaskDto::class.java) ?: emptyList()
                trySend(tasks)
            }
        awaitClose { listener.remove() }
    }

    suspend fun updateTask(workspaceId: String, projectId: String, taskId: String, updates: Map<String, Any>) {
        workspacesCollection
            .document(workspaceId)
            .collection("projects")
            .document(projectId)
            .collection("tasks")
            .document(taskId)
            .update(updates)
            .await()
    }*/


    // Add these methods to your existing FirestoreDataSource.kt

    // TASK OPERATIONS
    suspend fun createTask(
        workspaceId: String,
        projectId: String,
        taskDto: TaskDto
    ): String {
        val docRef = workspacesCollection
            .document(workspaceId)
            .collection("projects")
            .document(projectId)
            .collection("tasks")
            .add(taskDto)
            .await()
        return docRef.id
    }

    fun observeProjectTasks(
        workspaceId: String,
        projectId: String
    ): Flow<List<TaskDto>> = callbackFlow {
        val listener = workspacesCollection
            .document(workspaceId)
            .collection("projects")
            .document(projectId)
            .collection("tasks")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val tasks = snapshot?.toObjects(TaskDto::class.java) ?: emptyList()
                trySend(tasks)
            }
        awaitClose { listener.remove() }
    }

    suspend fun getTask(
        workspaceId: String,
        projectId: String,
        taskId: String
    ): TaskDto? {
        return workspacesCollection
            .document(workspaceId)
            .collection("projects")
            .document(projectId)
            .collection("tasks")
            .document(taskId)
            .get()
            .await()
            .toObject(TaskDto::class.java)
    }

    suspend fun updateTask(
        workspaceId: String,
        projectId: String,
        taskId: String,
        updates: Map<String, Any>
    ) {
        workspacesCollection
            .document(workspaceId)
            .collection("projects")
            .document(projectId)
            .collection("tasks")
            .document(taskId)
            .update(updates)
            .await()
    }

    suspend fun deleteTask(
        workspaceId: String,
        projectId: String,
        taskId: String
    ) {
        workspacesCollection
            .document(workspaceId)
            .collection("projects")
            .document(projectId)
            .collection("tasks")
            .document(taskId)
            .delete()
            .await()
    }
    suspend fun updateWorkspace(workspaceId: String, updates: Map<String, Any>) {
        workspacesCollection.document(workspaceId)
            .update(updates)
            .await()
    }

    suspend fun getWorkspaceByInviteCode(inviteCode: String): List<WorkspaceDto> {
        return workspacesCollection
            .whereEqualTo("inviteCode", inviteCode)
            .get()
            .await()
            .toObjects(WorkspaceDto::class.java)
    }

    suspend fun deleteWorkspace(workspaceId: String) {
        workspacesCollection.document(workspaceId)
            .delete()
            .await()
    }

    // Add these methods to your existing FirestoreDataSource.kt

    // PROJECT OPERATIONS
    suspend fun createProject(workspaceId: String, projectDto: ProjectDto): String {
        val docRef = workspacesCollection
            .document(workspaceId)
            .collection("projects")
            .add(projectDto)
            .await()
        return docRef.id
    }

    fun observeWorkspaceProjects(workspaceId: String): Flow<List<ProjectDto>> = callbackFlow {
        val listener = workspacesCollection
            .document(workspaceId)
            .collection("projects")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val projects = snapshot?.toObjects(ProjectDto::class.java) ?: emptyList()
                trySend(projects)
            }
        awaitClose { listener.remove() }
    }

    suspend fun getProject(workspaceId: String, projectId: String): ProjectDto? {
        return workspacesCollection
            .document(workspaceId)
            .collection("projects")
            .document(projectId)
            .get()
            .await()
            .toObject(ProjectDto::class.java)
    }

    suspend fun updateProject(
        workspaceId: String,
        projectId: String,
        updates: Map<String, Any>
    ) {
        workspacesCollection
            .document(workspaceId)
            .collection("projects")
            .document(projectId)
            .update(updates)
            .await()
    }

    suspend fun deleteProject(workspaceId: String, projectId: String) {
        workspacesCollection
            .document(workspaceId)
            .collection("projects")
            .document(projectId)
            .delete()
            .await()
    }


}