// File: presentation/ui/task/TaskBoardViewModel.kt
package com.markeskander.teamsync.presentation.ui.task

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.markeskander.teamsync.domain.common.Resource
import com.markeskander.teamsync.domain.entities.Project
import com.markeskander.teamsync.domain.entities.Task
import com.markeskander.teamsync.domain.entities.TaskPriority
import com.markeskander.teamsync.domain.entities.TaskStatus
import com.markeskander.teamsync.domain.usecases.auth.GetCurrentUserUseCase
import com.markeskander.teamsync.domain.usecases.task.CreateTaskUseCase
import com.markeskander.teamsync.domain.usecases.task.DeleteTaskUseCase
import com.markeskander.teamsync.domain.usecases.task.GetProjectTasksUseCase
import com.markeskander.teamsync.domain.usecases.task.UpdateTaskStatusUseCase
import com.markeskander.teamsync.domain.usecases.task.UpdateTaskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// ===== MVI STATE =====
data class TaskBoardState(
    val isLoading: Boolean = false,
    val project: Project? = null,
    val tasks: List<Task> = emptyList(),
    val currentUserId: String? = null,
    val error: String? = null,
    val selectedFilter: TaskFilter = TaskFilter.ALL
)

enum class TaskFilter {
    ALL,
    MY_TASKS,
    UNASSIGNED
}

// Group tasks by status for Kanban board
data class TasksByStatus(
    val todo: List<Task>,
    val inProgress: List<Task>,
    val review: List<Task>,
    val done: List<Task>
)

// ===== MVI EVENTS =====
sealed class TaskBoardEvent {
    data class LoadProject(val project: Project) : TaskBoardEvent()
    data class CreateTask(
        val title: String,
        val description: String?,
        val priority: TaskPriority,
        val assigneeId: String?,
        val dueDate: Long?
    ) : TaskBoardEvent()
    data class UpdateTaskStatus(val taskId: String, val newStatus: TaskStatus) : TaskBoardEvent()

    // NEW EVENT - Add this
    data class UpdateTask(
        val taskId: String,
        val title: String,
        val description: String?,
        val priority: TaskPriority,
        val assigneeId: String?,
        val dueDate: Long?
    ) : TaskBoardEvent()

    data class DeleteTask(val taskId: String) : TaskBoardEvent()
    data class SelectFilter(val filter: TaskFilter) : TaskBoardEvent()
    object ClearError : TaskBoardEvent()
}

// ===== MVI EFFECTS =====
sealed class TaskBoardEffect {
    data class NavigateToTaskDetail(val taskId: String) : TaskBoardEffect()
    data class ShowToast(val message: String) : TaskBoardEffect()
    object CloseDialog : TaskBoardEffect()
}

@HiltViewModel
class TaskBoardViewModel @Inject constructor(
    private val getProjectTasksUseCase: GetProjectTasksUseCase,
    private val createTaskUseCase: CreateTaskUseCase,
    private val updateTaskStatusUseCase: UpdateTaskStatusUseCase,
    private val updateTaskUseCase: UpdateTaskUseCase,
    private val deleteTaskUseCase: DeleteTaskUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(TaskBoardState())
    val state: StateFlow<TaskBoardState> = _state.asStateFlow()

    private val _effect = MutableStateFlow<TaskBoardEffect?>(null)
    val effect: StateFlow<TaskBoardEffect?> = _effect.asStateFlow()

    init {
        loadCurrentUser()
    }

    fun onEvent(event: TaskBoardEvent) {
        when (event) {
            is TaskBoardEvent.LoadProject -> loadProject(event.project)
            is TaskBoardEvent.CreateTask -> createTask(
                event.title,
                event.description,
                event.priority,
                event.assigneeId,
                event.dueDate
            )
            is TaskBoardEvent.UpdateTaskStatus -> updateTaskStatus(event.taskId, event.newStatus)

            // NEW - Add this case
            is TaskBoardEvent.UpdateTask -> updateTask(
                event.taskId,
                event.title,
                event.description,
                event.priority,
                event.assigneeId,
                event.dueDate
            )

            is TaskBoardEvent.DeleteTask -> deleteTask(event.taskId)
            is TaskBoardEvent.SelectFilter -> selectFilter(event.filter)
            is TaskBoardEvent.ClearError -> clearError()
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

    private fun loadProject(project: Project) {
        _state.value = _state.value.copy(project = project)
        loadTasks(project.workspaceId, project.id)
    }

    private fun loadTasks(workspaceId: String, projectId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            getProjectTasksUseCase(
                GetProjectTasksUseCase.Params(workspaceId, projectId)
            ).collect { tasks ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    tasks = tasks
                )
            }
        }
    }

    private fun createTask(
        title: String,
        description: String?,
        priority: TaskPriority,
        assigneeId: String?,
        dueDate: Long?
    ) {
        viewModelScope.launch {
            val project = _state.value.project
            val userId = _state.value.currentUserId

            if (project == null || userId == null) {
                _state.value = _state.value.copy(error = "Missing project or user info")
                return@launch
            }

            _state.value = _state.value.copy(isLoading = true, error = null)

            when (val result = createTaskUseCase(
                CreateTaskUseCase.Params(
                    workspaceId = project.workspaceId,
                    projectId = project.id,
                    title = title,
                    description = description,
                    priority = priority,
                    assigneeId = assigneeId,
                    dueDate = dueDate,
                    creatorId = userId
                )
            )) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(isLoading = false)
                    _effect.value = TaskBoardEffect.ShowToast("Task created!")
                    _effect.value = TaskBoardEffect.CloseDialog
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

    private fun updateTaskStatus(taskId: String, newStatus: TaskStatus) {
        viewModelScope.launch {
            val project = _state.value.project ?: return@launch

            when (val result = updateTaskStatusUseCase(
                UpdateTaskStatusUseCase.Params(
                    workspaceId = project.workspaceId,
                    projectId = project.id,
                    taskId = taskId,
                    newStatus = newStatus
                )
            )) {
                is Resource.Success -> {
                    _effect.value = TaskBoardEffect.ShowToast("Task moved to ${newStatus.name}")
                }
                is Resource.Error -> {
                    _effect.value = TaskBoardEffect.ShowToast(
                        result.message ?: "Failed to update task"
                    )
                }
                else -> {}
            }
        }
    }

    private fun updateTask(
        taskId: String,
        title: String,
        description: String?,
        priority: TaskPriority,
        assigneeId: String?,
        dueDate: Long?
    ) {
        viewModelScope.launch {
            val project = _state.value.project ?: return@launch

            when (val result = updateTaskUseCase(
                UpdateTaskUseCase.Params(
                    workspaceId = project.workspaceId,
                    projectId = project.id,
                    taskId = taskId,
                    title = title,
                    description = description,
                    priority = priority,
                    assigneeId = assigneeId,
                    dueDate = dueDate
                )
            )) {
                is Resource.Success -> {
                    _effect.value = TaskBoardEffect.ShowToast("Task updated!")
                }
                is Resource.Error -> {
                    _effect.value = TaskBoardEffect.ShowToast(
                        result.message ?: "Failed to update task"
                    )
                }
                else -> {}
            }
        }
    }


    private fun deleteTask(taskId: String) {
        viewModelScope.launch {
            val project = _state.value.project ?: return@launch

            when (val result = deleteTaskUseCase(
                DeleteTaskUseCase.Params(
                    workspaceId = project.workspaceId,
                    projectId = project.id,
                    taskId = taskId
                )
            )) {
                is Resource.Success -> {
                    _effect.value = TaskBoardEffect.ShowToast("Task deleted")
                }
                is Resource.Error -> {
                    _effect.value = TaskBoardEffect.ShowToast(
                        result.message ?: "Failed to delete task"
                    )
                }
                else -> {}
            }
        }
    }

    private fun selectFilter(filter: TaskFilter) {
        _state.value = _state.value.copy(selectedFilter = filter)
    }

    private fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    fun consumeEffect() {
        _effect.value = null
    }

    // Helper function to group tasks by status for Kanban view
    fun getTasksByStatus(): TasksByStatus {
        val allTasks = when (_state.value.selectedFilter) {
            TaskFilter.ALL -> _state.value.tasks
            TaskFilter.MY_TASKS -> _state.value.tasks.filter {
                it.assigneeId == _state.value.currentUserId
            }
            TaskFilter.UNASSIGNED -> _state.value.tasks.filter { it.assigneeId == null }
        }

        return TasksByStatus(
            todo = allTasks.filter { it.status == TaskStatus.TODO },
            inProgress = allTasks.filter { it.status == TaskStatus.IN_PROGRESS },
            review = allTasks.filter { it.status == TaskStatus.REVIEW },
            done = allTasks.filter { it.status == TaskStatus.DONE }
        )
    }
}