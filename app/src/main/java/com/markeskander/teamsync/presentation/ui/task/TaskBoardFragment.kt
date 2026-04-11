// todo : delete comment


/*




// File: presentation/ui/task/TaskBoardFragment.kt
package com.markeskander.teamsync.presentation.ui.task

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.markeskander.teamsync.R
import com.markeskander.teamsync.databinding.FragmentTaskBoardBinding
import com.markeskander.teamsync.domain.entities.Project
import com.markeskander.teamsync.domain.entities.TaskStatus
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class TaskBoardFragment : Fragment() {

    private var _binding: FragmentTaskBoardBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TaskBoardViewModel by viewModels()

    private lateinit var todoAdapter: TaskAdapter
    private lateinit var inProgressAdapter: TaskAdapter
    private lateinit var reviewAdapter: TaskAdapter
    private lateinit var doneAdapter: TaskAdapter

    private var project: Project? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskBoardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Get project from arguments
        project = arguments?.getSerializable("project") as? Project

        project?.let {
            viewModel.onEvent(TaskBoardEvent.LoadProject(it))
            setupUI(it)
        }

        setupRecyclerViews()
        setupListeners()
        observeState()
        observeEffects()
    }

    private fun setupUI(project: Project) {
        binding.apply {
            toolbar.title = project.name
            tvProjectDescription.text = project.description ?: "No description"
        }
    }

    private fun setupRecyclerViews() {
        // Todo adapter
        todoAdapter = TaskAdapter(
            onTaskClick = { task ->
                Toast.makeText(context, "Task: ${task.title}", Toast.LENGTH_SHORT).show()
            },
            onTaskLongClick = { task ->
                showDeleteTaskDialog(task.id, task.title)
            },
            onStatusChange = { taskId, newStatus ->
                viewModel.onEvent(TaskBoardEvent.UpdateTaskStatus(taskId, newStatus))
            }
        )

        binding.rvTodo.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = todoAdapter
        }

        // In Progress adapter
        inProgressAdapter = TaskAdapter(
            onTaskClick = { task ->
                Toast.makeText(context, "Task: ${task.title}", Toast.LENGTH_SHORT).show()
            },
            onTaskLongClick = { task ->
                showDeleteTaskDialog(task.id, task.title)
            },
            onStatusChange = { taskId, newStatus ->
                viewModel.onEvent(TaskBoardEvent.UpdateTaskStatus(taskId, newStatus))
            }
        )

        binding.rvInProgress.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = inProgressAdapter
        }

        // Review adapter
        reviewAdapter = TaskAdapter(
            onTaskClick = { task ->
                Toast.makeText(context, "Task: ${task.title}", Toast.LENGTH_SHORT).show()
            },
            onTaskLongClick = { task ->
                showDeleteTaskDialog(task.id, task.title)
            },
            onStatusChange = { taskId, newStatus ->
                viewModel.onEvent(TaskBoardEvent.UpdateTaskStatus(taskId, newStatus))
            }
        )

        binding.rvReview.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = reviewAdapter
        }

        // Done adapter
        doneAdapter = TaskAdapter(
            onTaskClick = { task ->
                Toast.makeText(context, "Task: ${task.title}", Toast.LENGTH_SHORT).show()
            },
            onTaskLongClick = { task ->
                showDeleteTaskDialog(task.id, task.title)
            },
            onStatusChange = { taskId, newStatus ->
                viewModel.onEvent(TaskBoardEvent.UpdateTaskStatus(taskId, newStatus))
            }
        )

        binding.rvDone.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = doneAdapter
        }
    }

    private fun setupListeners() {
        binding.apply {
            // Back button
            toolbar.setNavigationOnClickListener {
                findNavController().navigateUp()
            }

            // Create task FAB
            fabCreateTask.setOnClickListener {
                showCreateTaskDialog()
            }

            // Filter chips
            chipGroupFilter.setOnCheckedStateChangeListener { group, checkedIds ->
                when (checkedIds.firstOrNull()) {
                    R.id.chipAll -> viewModel.onEvent(TaskBoardEvent.SelectFilter(TaskFilter.ALL))
                    R.id.chipMyTasks -> viewModel.onEvent(TaskBoardEvent.SelectFilter(TaskFilter.MY_TASKS))
                    R.id.chipUnassigned -> viewModel.onEvent(TaskBoardEvent.SelectFilter(TaskFilter.UNASSIGNED))
                }
            }
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    updateUI(state)
                }
            }
        }
    }

    private fun observeEffects() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.effect.collect { effect ->
                    when (effect) {
                        is TaskBoardEffect.NavigateToTaskDetail -> {
                            Toast.makeText(context, "Open task detail", Toast.LENGTH_SHORT).show()
                            viewModel.consumeEffect()
                        }
                        is TaskBoardEffect.ShowToast -> {
                            Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                            viewModel.consumeEffect()
                        }
                        is TaskBoardEffect.CloseDialog -> {
                            viewModel.consumeEffect()
                        }
                        null -> {}
                    }
                }
            }
        }
    }

    private fun updateUI(state: TaskBoardState) {
        binding.apply {
            progressBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE

            // Get tasks grouped by status
            val tasksByStatus = viewModel.getTasksByStatus()

            // Update adapters
            todoAdapter.submitList(tasksByStatus.todo)
            inProgressAdapter.submitList(tasksByStatus.inProgress)
            reviewAdapter.submitList(tasksByStatus.review)
            doneAdapter.submitList(tasksByStatus.done)

            // Update counts
            tvTodoCount.text = "${tasksByStatus.todo.size}"
            tvInProgressCount.text = "${tasksByStatus.inProgress.size}"
            tvReviewCount.text = "${tasksByStatus.review.size}"
            tvDoneCount.text = "${tasksByStatus.done.size}"

            // Show empty states
            llEmptyTodo.visibility = if (tasksByStatus.todo.isEmpty()) View.VISIBLE else View.GONE
            llEmptyInProgress.visibility = if (tasksByStatus.inProgress.isEmpty()) View.VISIBLE else View.GONE
            llEmptyReview.visibility = if (tasksByStatus.review.isEmpty()) View.VISIBLE else View.GONE
            llEmptyDone.visibility = if (tasksByStatus.done.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun showCreateTaskDialog() {
        val dialog = CreateTaskDialogFragment { title, description, priority, assigneeId, dueDate ->
            viewModel.onEvent(
                TaskBoardEvent.CreateTask(
                    title = title,
                    description = description,
                    priority = priority,
                    assigneeId = assigneeId,
                    dueDate = dueDate
                )
            )
        }
        dialog.show(childFragmentManager, "CreateTaskDialog")
    }

    private fun showDeleteTaskDialog(taskId: String, taskTitle: String) {
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Delete Task")
            .setMessage("Delete \"$taskTitle\"?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.onEvent(TaskBoardEvent.DeleteTask(taskId))
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}*/


// File: presentation/ui/task/TaskBoardFragment.kt
// REPLACE your existing TaskBoardFragment with this updated version

package com.markeskander.teamsync.presentation.ui.task

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.markeskander.teamsync.R
import com.markeskander.teamsync.databinding.FragmentTaskBoardBinding
import com.markeskander.teamsync.domain.entities.Project
import com.markeskander.teamsync.domain.entities.Task
import com.markeskander.teamsync.domain.entities.TaskStatus
import com.markeskander.teamsync.domain.entities.WorkspaceMember
import com.markeskander.teamsync.presentation.ui.workspace.detail.WorkspaceDetailViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class TaskBoardFragment : Fragment() {

    private var _binding: FragmentTaskBoardBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TaskBoardViewModel by viewModels()
    private val workspaceViewModel: WorkspaceDetailViewModel by viewModels()  // NEW

    private lateinit var todoAdapter: TaskAdapter
    private lateinit var inProgressAdapter: TaskAdapter
    private lateinit var reviewAdapter: TaskAdapter
    private lateinit var doneAdapter: TaskAdapter

    private var project: Project? = null
    private var workspace: com.markeskander.teamsync.domain.entities.Workspace? = null  // ADD THIS
    private var workspaceMembers: List<WorkspaceMember> = emptyList()  // NEW

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskBoardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        project = arguments?.getSerializable("project") as? Project
        workspace = arguments?.getSerializable("workspace") as? com.markeskander.teamsync.domain.entities.Workspace  // ADD THIS

        project?.let {
            viewModel.onEvent(TaskBoardEvent.LoadProject(it))
            setupUI(it)

            // Load workspace members for assignment
            //loadWorkspaceMembers(it.workspaceId)
        }

        workspace?.let {
            workspaceViewModel.onEvent(
                com.markeskander.teamsync.presentation.ui.workspace.detail.WorkspaceDetailEvent.LoadWorkspace(it)
            )
        }

        setupRecyclerViews()
        setupListeners()
        observeState()
        observeEffects()
        observeWorkspaceMembers()  // NEW
    }

    private fun setupUI(project: Project) {
        binding.apply {
            toolbar.title = project.name
            tvProjectDescription.text = project.description ?: "No description"
        }
    }

    private fun loadWorkspaceMembers(workspaceId: String) {
        workspaceViewModel.onEvent(
            com.markeskander.teamsync.presentation.ui.workspace.detail.WorkspaceDetailEvent.LoadMembers
        )
    }

    private fun observeWorkspaceMembers() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                workspaceViewModel.state.collect { state ->
                    workspaceMembers = state.members
                }
            }
        }
    }

    private fun setupRecyclerViews() {
        // Helper function to create adapters
        fun createAdapter() = TaskAdapter(
            onTaskClick = { task ->
                showEditTaskDialog(task)  // CHANGED
            },
            onTaskLongClick = { task ->
                showDeleteTaskDialog(task.id, task.title)
            },
            onStatusChange = { taskId, newStatus ->
                viewModel.onEvent(TaskBoardEvent.UpdateTaskStatus(taskId, newStatus))
            },
            onAssignClick = { task ->  // NEW
                showAssignTaskDialog(task)
            },
            onEditClick = { task ->  // NEW
                showEditTaskDialog(task)
            }
        )

        todoAdapter = createAdapter()
        inProgressAdapter = createAdapter()
        reviewAdapter = createAdapter()
        doneAdapter = createAdapter()

        binding.rvTodo.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = todoAdapter
        }

        binding.rvInProgress.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = inProgressAdapter
        }

        binding.rvReview.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = reviewAdapter
        }

        binding.rvDone.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = doneAdapter
        }
    }

    private fun setupListeners() {
        binding.apply {
            toolbar.setNavigationOnClickListener {
                findNavController().navigateUp()
            }

            fabCreateTask.setOnClickListener {
                showCreateTaskDialog()
            }

            chipGroupFilter.setOnCheckedStateChangeListener { group, checkedIds ->
                when (checkedIds.firstOrNull()) {
                    R.id.chipAll -> viewModel.onEvent(TaskBoardEvent.SelectFilter(TaskFilter.ALL))
                    R.id.chipMyTasks -> viewModel.onEvent(TaskBoardEvent.SelectFilter(TaskFilter.MY_TASKS))
                    R.id.chipUnassigned -> viewModel.onEvent(TaskBoardEvent.SelectFilter(TaskFilter.UNASSIGNED))
                }
            }
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    updateUI(state)
                }
            }
        }
    }

    private fun observeEffects() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.effect.collect { effect ->
                    when (effect) {
                        is TaskBoardEffect.NavigateToTaskDetail -> {
                            Toast.makeText(context, "Open task detail", Toast.LENGTH_SHORT).show()
                            viewModel.consumeEffect()
                        }
                        is TaskBoardEffect.ShowToast -> {
                            Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                            viewModel.consumeEffect()
                        }
                        is TaskBoardEffect.CloseDialog -> {
                            viewModel.consumeEffect()
                        }
                        null -> {}
                    }
                }
            }
        }
    }

    private fun updateUI(state: TaskBoardState) {
        binding.apply {
            progressBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE

            val tasksByStatus = viewModel.getTasksByStatus()

            todoAdapter.submitList(tasksByStatus.todo)
            inProgressAdapter.submitList(tasksByStatus.inProgress)
            reviewAdapter.submitList(tasksByStatus.review)
            doneAdapter.submitList(tasksByStatus.done)

            tvTodoCount.text = "${tasksByStatus.todo.size}"
            tvInProgressCount.text = "${tasksByStatus.inProgress.size}"
            tvReviewCount.text = "${tasksByStatus.review.size}"
            tvDoneCount.text = "${tasksByStatus.done.size}"

            llEmptyTodo.visibility = if (tasksByStatus.todo.isEmpty()) View.VISIBLE else View.GONE
            llEmptyInProgress.visibility = if (tasksByStatus.inProgress.isEmpty()) View.VISIBLE else View.GONE
            llEmptyReview.visibility = if (tasksByStatus.review.isEmpty()) View.VISIBLE else View.GONE
            llEmptyDone.visibility = if (tasksByStatus.done.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun showCreateTaskDialog() {
        val dialog = CreateTaskDialogFragment { title, description, priority, assigneeId, dueDate ->
            viewModel.onEvent(
                TaskBoardEvent.CreateTask(
                    title = title,
                    description = description,
                    priority = priority,
                    assigneeId = assigneeId,
                    dueDate = dueDate
                )
            )
        }
        dialog.show(childFragmentManager, "CreateTaskDialog")
    }

    // NEW: Show assign task dialog
    private fun showAssignTaskDialog(task: Task) {
        if (workspaceMembers.isEmpty()) {
            Toast.makeText(context, "Loading members...", Toast.LENGTH_SHORT).show()
            return
        }

        val dialog = AssignTaskDialogFragment(
            members = workspaceMembers,
            currentAssigneeId = task.assigneeId,
            onAssignSelected = { memberId ->
                if (memberId.isEmpty()) {
                    // Unassign
                    viewModel.onEvent(
                        TaskBoardEvent.UpdateTask(
                            taskId = task.id,
                            title = task.title,
                            description = task.description,
                            priority = task.priority,
                            assigneeId = null,
                            dueDate = task.dueDate
                        )
                    )
                } else {
                    // Assign to member
                    viewModel.onEvent(
                        TaskBoardEvent.UpdateTask(
                            taskId = task.id,
                            title = task.title,
                            description = task.description,
                            priority = task.priority,
                            assigneeId = memberId,
                            dueDate = task.dueDate
                        )
                    )
                }
            }
        )
        dialog.show(childFragmentManager, "AssignTaskDialog")
    }

    // NEW: Show edit task dialog
    private fun showEditTaskDialog(task: Task) {
        val dialog = EditTaskDialogFragment(
            task = task,
            onSaveClicked = { title, description, priority, dueDate ->
                viewModel.onEvent(
                    TaskBoardEvent.UpdateTask(
                        taskId = task.id,
                        title = title,
                        description = description,
                        priority = priority,
                        assigneeId = task.assigneeId,
                        dueDate = dueDate
                    )
                )
            }
        )
        dialog.show(childFragmentManager, "EditTaskDialog")
    }

    private fun showDeleteTaskDialog(taskId: String, taskTitle: String) {
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Delete Task")
            .setMessage("Delete \"$taskTitle\"?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.onEvent(TaskBoardEvent.DeleteTask(taskId))
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}