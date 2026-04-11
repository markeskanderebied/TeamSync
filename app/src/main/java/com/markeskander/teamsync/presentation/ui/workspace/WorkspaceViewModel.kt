// File: presentation/ui/workspace/WorkspaceViewModel.kt
package com.markeskander.teamsync.presentation.ui.workspace

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.markeskander.teamsync.domain.common.Resource
import com.markeskander.teamsync.domain.entities.Workspace
import com.markeskander.teamsync.domain.entities.WorkspaceMember
import com.markeskander.teamsync.domain.usecases.auth.GetCurrentUserUseCase
import com.markeskander.teamsync.domain.usecases.workspace.CreateWorkspaceUseCase
import com.markeskander.teamsync.domain.usecases.workspace.GetUserWorkspacesUseCase
import com.markeskander.teamsync.domain.usecases.workspace.GetWorkspaceMembersUseCase
import com.markeskander.teamsync.domain.usecases.workspace.JoinWorkspaceUseCase
import com.markeskander.teamsync.domain.usecases.workspace.LeaveWorkspaceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// ===== MVI STATE =====
data class WorkspaceState(
    val isLoading: Boolean = false,
    val workspaces: List<Workspace> = emptyList(),
    val selectedWorkspace: Workspace? = null,
    val workspaceMembers: List<WorkspaceMember> = emptyList(),
    val error: String? = null,
    val currentUserId: String? = null
)

// ===== MVI EVENTS =====
sealed class WorkspaceEvent {
    data class LoadWorkspaces(val userId: String) : WorkspaceEvent()
    data class CreateWorkspace(val name: String, val description: String?) : WorkspaceEvent()
    data class JoinWorkspace(val inviteCode: String) : WorkspaceEvent()
    data class SelectWorkspace(val workspace: Workspace) : WorkspaceEvent()
    data class LoadWorkspaceMembers(val workspaceId: String) : WorkspaceEvent()
    data class LeaveWorkspace(val workspaceId: String) : WorkspaceEvent()
    object ClearError : WorkspaceEvent()
}

// ===== MVI EFFECTS =====
sealed class WorkspaceEffect {
    data class NavigateToWorkspaceDetail(val workspaceId: String) : WorkspaceEffect()
    data class ShowToast(val message: String) : WorkspaceEffect()
    object CloseDialog : WorkspaceEffect()
}

@HiltViewModel
class WorkspaceViewModel @Inject constructor(
    private val getUserWorkspacesUseCase: GetUserWorkspacesUseCase,
    private val createWorkspaceUseCase: CreateWorkspaceUseCase,
    private val joinWorkspaceUseCase: JoinWorkspaceUseCase,
    private val getWorkspaceMembersUseCase: GetWorkspaceMembersUseCase,
    private val leaveWorkspaceUseCase: LeaveWorkspaceUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(WorkspaceState())
    val state: StateFlow<WorkspaceState> = _state.asStateFlow()

    private val _effect = MutableStateFlow<WorkspaceEffect?>(null)
    val effect: StateFlow<WorkspaceEffect?> = _effect.asStateFlow()

    init {
        loadCurrentUser()
    }

    fun onEvent(event: WorkspaceEvent) {
        when (event) {
            is WorkspaceEvent.LoadWorkspaces -> loadWorkspaces(event.userId)
            is WorkspaceEvent.CreateWorkspace -> createWorkspace(event.name, event.description)
            is WorkspaceEvent.JoinWorkspace -> joinWorkspace(event.inviteCode)
            is WorkspaceEvent.SelectWorkspace -> selectWorkspace(event.workspace)
            is WorkspaceEvent.LoadWorkspaceMembers -> loadWorkspaceMembers(event.workspaceId)
            is WorkspaceEvent.LeaveWorkspace -> leaveWorkspace(event.workspaceId)
            is WorkspaceEvent.ClearError -> clearError()
        }
    }

    private fun loadCurrentUser() {
        viewModelScope.launch {
            when (val result = getCurrentUserUseCase(Unit)) {
                is Resource.Success -> {
                    val userId = result.data?.id
                    _state.value = _state.value.copy(currentUserId = userId)
                    userId?.let { loadWorkspaces(it) }
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        error = "Failed to load user: ${result.message}"
                    )
                }
                else -> {}
            }
        }
    }

    private fun loadWorkspaces(userId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)

            getUserWorkspacesUseCase(userId).collect { workspaces ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    workspaces = workspaces,
                    error = null
                )
            }
        }
    }

    private fun createWorkspace(name: String, description: String?) {
        viewModelScope.launch {
            val userId = _state.value.currentUserId
            if (userId == null) {
                _state.value = _state.value.copy(error = "User not logged in")
                return@launch
            }

            _state.value = _state.value.copy(isLoading = true, error = null)

            when (val result = createWorkspaceUseCase(
                CreateWorkspaceUseCase.Params(name, description, userId)
            )) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(isLoading = false)
                    _effect.value = WorkspaceEffect.ShowToast("Workspace created successfully!")
                    _effect.value = WorkspaceEffect.CloseDialog
                    result.data?.let { workspace ->
                        _effect.value = WorkspaceEffect.NavigateToWorkspaceDetail(workspace.id)
                    }
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = result.message ?: "Failed to create workspace"
                    )
                }
                else -> {}
            }
        }
    }

    private fun joinWorkspace(inviteCode: String) {
        viewModelScope.launch {
            val userId = _state.value.currentUserId
            if (userId == null) {
                _state.value = _state.value.copy(error = "User not logged in")
                return@launch
            }

            _state.value = _state.value.copy(isLoading = true, error = null)

            try {
                when (val result = joinWorkspaceUseCase(
                    JoinWorkspaceUseCase.Params(inviteCode, userId)
                )) {
                    is Resource.Success -> {
                        _state.value = _state.value.copy(isLoading = false)
                        _effect.value = WorkspaceEffect.ShowToast("Joined workspace successfully!")
                        _effect.value = WorkspaceEffect.CloseDialog
                        result.data?.let { workspace ->
                            _effect.value = WorkspaceEffect.NavigateToWorkspaceDetail(workspace.id)
                        }
                        // Refresh the workspace list
                        loadWorkspaces(userId)
                    }
                    is Resource.Error -> {
                        _state.value = _state.value.copy(
                            isLoading = false,
                            error = result.message ?: "Failed to join workspace"
                        )
                        _effect.value = WorkspaceEffect.ShowToast(result.message ?: "Failed to join workspace")
                    }
                    else -> {
                        _state.value = _state.value.copy(
                            isLoading = false,
                            error = "Unknown error occurred"
                        )
                    }
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to join workspace"
                )
                _effect.value = WorkspaceEffect.ShowToast(e.message ?: "Failed to join workspace")
            }
        }
    }

    private fun selectWorkspace(workspace: Workspace) {
        _state.value = _state.value.copy(selectedWorkspace = workspace)
        _effect.value = WorkspaceEffect.NavigateToWorkspaceDetail(workspace.id)
    }

    private fun loadWorkspaceMembers(workspaceId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            when (val result = getWorkspaceMembersUseCase(workspaceId)) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        workspaceMembers = result.data ?: emptyList()
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                else -> {}
            }
        }
    }

    private fun leaveWorkspace(workspaceId: String) {
        viewModelScope.launch {
            val userId = _state.value.currentUserId ?: return@launch

            _state.value = _state.value.copy(isLoading = true)

            when (val result = leaveWorkspaceUseCase(
                LeaveWorkspaceUseCase.Params(workspaceId, userId)
            )) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(isLoading = false)
                    _effect.value = WorkspaceEffect.ShowToast("Left workspace")
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                else -> {}
            }
        }
    }

    private fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    fun consumeEffect() {
        _effect.value = null
    }
}