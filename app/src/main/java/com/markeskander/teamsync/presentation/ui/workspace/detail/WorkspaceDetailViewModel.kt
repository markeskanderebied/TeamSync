package com.markeskander.teamsync.presentation.ui.workspace.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.markeskander.teamsync.domain.common.Resource
import com.markeskander.teamsync.domain.entities.Project
import com.markeskander.teamsync.domain.entities.Workspace
import com.markeskander.teamsync.domain.entities.WorkspaceMember
import com.markeskander.teamsync.domain.usecases.auth.GetCurrentUserUseCase
import com.markeskander.teamsync.domain.usecases.project.CreateProjectUseCase
import com.markeskander.teamsync.domain.usecases.project.DeleteProjectUseCase
import com.markeskander.teamsync.domain.usecases.project.GetWorkspaceProjectsUseCase
import com.markeskander.teamsync.domain.usecases.workspace.GetWorkspaceMembersUseCase
import com.markeskander.teamsync.domain.usecases.workspace.LeaveWorkspaceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// ===== MVI STATE =====
data class WorkspaceDetailState(
    val isLoading: Boolean = false,
    val workspace: Workspace? = null,
    val projects: List<Project> = emptyList(),
    val members: List<WorkspaceMember> = emptyList(),
    val currentUserId: String? = null,
    val error: String? = null,
    val selectedTab: Int = 0 // 0 = Projects, 1 = Members
)

// ===== MVI EVENTS =====
sealed class WorkspaceDetailEvent {
    data class LoadWorkspace(val workspace: Workspace) : WorkspaceDetailEvent()
    data class CreateProject(val name: String, val description: String?, val color: String) : WorkspaceDetailEvent()
    data class DeleteProject(val projectId: String) : WorkspaceDetailEvent()
    data class SelectTab(val tabIndex: Int) : WorkspaceDetailEvent()
    object LoadMembers : WorkspaceDetailEvent()
    object LeaveWorkspace : WorkspaceDetailEvent()
    object ClearError : WorkspaceDetailEvent()
}

// ===== MVI EFFECTS =====
sealed class WorkspaceDetailEffect {
    data class NavigateToProject(val workspaceId: String, val projectId: String) : WorkspaceDetailEffect()
    data class ShowToast(val message: String) : WorkspaceDetailEffect()
    object NavigateBack : WorkspaceDetailEffect()
    object CloseDialog : WorkspaceDetailEffect()
}

@HiltViewModel
class WorkspaceDetailViewModel @Inject constructor(
    private val getWorkspaceProjectsUseCase: GetWorkspaceProjectsUseCase,
    private val createProjectUseCase: CreateProjectUseCase,
    private val deleteProjectUseCase: DeleteProjectUseCase,
    private val getWorkspaceMembersUseCase: GetWorkspaceMembersUseCase,
    private val leaveWorkspaceUseCase: LeaveWorkspaceUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(WorkspaceDetailState())
    val state: StateFlow<WorkspaceDetailState> = _state.asStateFlow()

    private val _effect = MutableStateFlow<WorkspaceDetailEffect?>(null)
    val effect: StateFlow<WorkspaceDetailEffect?> = _effect.asStateFlow()

    init {
        loadCurrentUser()
    }

    fun onEvent(event: WorkspaceDetailEvent) {
        when (event) {
            is WorkspaceDetailEvent.LoadWorkspace -> loadWorkspace(event.workspace)
            is WorkspaceDetailEvent.CreateProject -> createProject(event.name, event.description, event.color)
            is WorkspaceDetailEvent.DeleteProject -> deleteProject(event.projectId)
            is WorkspaceDetailEvent.SelectTab -> selectTab(event.tabIndex)
            is WorkspaceDetailEvent.LoadMembers -> loadMembers()
            is WorkspaceDetailEvent.LeaveWorkspace -> leaveWorkspace()
            is WorkspaceDetailEvent.ClearError -> clearError()
        }
    }

    private fun loadCurrentUser() {
        viewModelScope.launch {
            when (val result = getCurrentUserUseCase(Unit)) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(currentUserId = result.data?.id)
                }
                else -> {}
            }
        }
    }

    private fun loadWorkspace(workspace: Workspace) {
        _state.value = _state.value.copy(workspace = workspace)
        loadProjects(workspace.id)
        loadMembers()
    }

    private fun loadProjects(workspaceId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            getWorkspaceProjectsUseCase(workspaceId).collect { projects ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    projects = projects
                )
            }
        }
    }

    private fun createProject(name: String, description: String?, color: String) {
        viewModelScope.launch {
            val workspace = _state.value.workspace
            val userId = _state.value.currentUserId

            if (workspace == null || userId == null) {
                _state.value = _state.value.copy(error = "Missing workspace or user info")
                return@launch
            }

            _state.value = _state.value.copy(isLoading = true, error = null)

            when (val result = createProjectUseCase(
                CreateProjectUseCase.Params(
                    workspaceId = workspace.id,
                    name = name,
                    description = description,
                    color = color,
                    userId = userId
                )
            )) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(isLoading = false)
                    _effect.value = WorkspaceDetailEffect.ShowToast("Project created!")
                    _effect.value = WorkspaceDetailEffect.CloseDialog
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

    private fun deleteProject(projectId: String) {
        viewModelScope.launch {
            val workspaceId = _state.value.workspace?.id ?: return@launch

            when (val result = deleteProjectUseCase(
                DeleteProjectUseCase.Params(workspaceId, projectId)
            )) {
                is Resource.Success -> {
                    _effect.value = WorkspaceDetailEffect.ShowToast("Project deleted")
                }
                is Resource.Error -> {
                    _effect.value = WorkspaceDetailEffect.ShowToast(
                        result.message ?: "Failed to delete project"
                    )
                }
                else -> {}
            }
        }
    }

    private fun loadMembers() {
        viewModelScope.launch {
            val workspaceId = _state.value.workspace?.id ?: return@launch

            _state.value = _state.value.copy(isLoading = true)

            when (val result = getWorkspaceMembersUseCase(workspaceId)) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        members = result.data ?: emptyList()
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

    private fun leaveWorkspace() {
        viewModelScope.launch {
            val workspaceId = _state.value.workspace?.id
            val userId = _state.value.currentUserId

            if (workspaceId == null || userId == null) return@launch

            when (val result = leaveWorkspaceUseCase(
                LeaveWorkspaceUseCase.Params(workspaceId, userId)
            )) {
                is Resource.Success -> {
                    _effect.value = WorkspaceDetailEffect.ShowToast("Left workspace")
                    _effect.value = WorkspaceDetailEffect.NavigateBack
                }
                is Resource.Error -> {
                    _effect.value = WorkspaceDetailEffect.ShowToast(
                        result.message ?: "Failed to leave workspace"
                    )
                }
                else -> {}
            }
        }
    }

    private fun selectTab(tabIndex: Int) {
        _state.value = _state.value.copy(selectedTab = tabIndex)
    }

    private fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    fun consumeEffect() {
        _effect.value = null
    }
}