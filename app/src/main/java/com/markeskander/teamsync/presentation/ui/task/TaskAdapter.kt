/*
// File: presentation/ui/task/TaskAdapter.kt
package com.markeskander.teamsync.presentation.ui.task

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.markeskander.teamsync.R
import com.markeskander.teamsync.databinding.ItemTaskCardBinding
import com.markeskander.teamsync.domain.entities.Task
import com.markeskander.teamsync.domain.entities.TaskPriority
import com.markeskander.teamsync.domain.entities.TaskStatus
import java.text.SimpleDateFormat
import java.util.*

class TaskAdapter(
    private val onTaskClick: (Task) -> Unit,
    private val onTaskLongClick: (Task) -> Unit,
    private val onStatusChange: (taskId: String, newStatus: TaskStatus) -> Unit
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(TaskDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TaskViewHolder(
        private val binding: ItemTaskCardBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(task: Task) {
            binding.apply {
                // Task title and description
                tvTaskTitle.text = task.title
                tvTaskDescription.text = task.description ?: "No description"
                tvTaskDescription.visibility = if (task.description.isNullOrBlank()) {
                    View.GONE
                } else {
                    View.VISIBLE
                }

                // Priority indicator
                when (task.priority) {
                    TaskPriority.HIGH -> {
                        viewPriorityIndicator.setBackgroundColor(Color.parseColor("#EF4444"))
                        tvPriority.text = "HIGH"
                        tvPriority.setTextColor(Color.parseColor("#EF4444"))
                    }
                    TaskPriority.MEDIUM -> {
                        viewPriorityIndicator.setBackgroundColor(Color.parseColor("#F59E0B"))
                        tvPriority.text = "MEDIUM"
                        tvPriority.setTextColor(Color.parseColor("#F59E0B"))
                    }
                    TaskPriority.LOW -> {
                        viewPriorityIndicator.setBackgroundColor(Color.parseColor("#10B981"))
                        tvPriority.text = "LOW"
                        tvPriority.setTextColor(Color.parseColor("#10B981"))
                    }
                }

                // Assignee
                if (task.assigneeId != null) {
                    tvAssignee.visibility = View.VISIBLE
                    tvAssignee.text = "👤 ${task.assigneeName ?: "Assigned"}"
                } else {
                    tvAssignee.visibility = View.VISIBLE
                    tvAssignee.text = "Unassigned"
                    tvAssignee.setTextColor(Color.parseColor("#9CA3AF"))
                }

                // Due date
                if (task.dueDate != null) {
                    tvDueDate.visibility = View.VISIBLE
                    val dateFormat = SimpleDateFormat("MMM dd", Locale.getDefault())
                    tvDueDate.text = "📅 ${dateFormat.format(Date(task.dueDate))}"

                    // Highlight overdue tasks
                    if (task.dueDate < System.currentTimeMillis() && task.status != TaskStatus.DONE) {
                        tvDueDate.setTextColor(Color.parseColor("#EF4444"))
                    }
                } else {
                    tvDueDate.visibility = View.GONE
                }

                // Click listeners
                root.setOnClickListener {
                    onTaskClick(task)
                }

                root.setOnLongClickListener {
                    onTaskLongClick(task)
                    true
                }

                // Status change buttons (simple version - tap to cycle)
                btnMoveNext.setOnClickListener {
                    val nextStatus = when (task.status) {
                        TaskStatus.TODO -> TaskStatus.IN_PROGRESS
                        TaskStatus.IN_PROGRESS -> TaskStatus.REVIEW
                        TaskStatus.REVIEW -> TaskStatus.DONE
                        TaskStatus.DONE -> TaskStatus.DONE // Already done
                    }
                    if (nextStatus != task.status) {
                        onStatusChange(task.id, nextStatus)
                    }
                }

                btnMovePrev.setOnClickListener {
                    val prevStatus = when (task.status) {
                        TaskStatus.TODO -> TaskStatus.TODO // Already at start
                        TaskStatus.IN_PROGRESS -> TaskStatus.TODO
                        TaskStatus.REVIEW -> TaskStatus.IN_PROGRESS
                        TaskStatus.DONE -> TaskStatus.REVIEW
                    }
                    if (prevStatus != task.status) {
                        onStatusChange(task.id, prevStatus)
                    }
                }

                // Show/hide movement buttons based on status
                btnMovePrev.visibility = if (task.status == TaskStatus.TODO) View.GONE else View.VISIBLE
                btnMoveNext.visibility = if (task.status == TaskStatus.DONE) View.GONE else View.VISIBLE
            }
        }
    }

    class TaskDiffCallback : DiffUtil.ItemCallback<Task>() {
        override fun areItemsTheSame(oldItem: Task, newItem: Task): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Task, newItem: Task): Boolean {
            return oldItem == newItem
        }
    }
}
*/
// todo : delete comments
package com.markeskander.teamsync.presentation.ui.task

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.markeskander.teamsync.R
import com.markeskander.teamsync.databinding.ItemTaskCardBinding
import com.markeskander.teamsync.domain.entities.Task
import com.markeskander.teamsync.domain.entities.TaskPriority
import com.markeskander.teamsync.domain.entities.TaskStatus
import java.text.SimpleDateFormat
import java.util.*

class TaskAdapter(
    private val onTaskClick: (Task) -> Unit,
    private val onTaskLongClick: (Task) -> Unit,
    private val onStatusChange: (taskId: String, newStatus: TaskStatus) -> Unit,
    private val onAssignClick: (Task) -> Unit,  // NEW
    private val onEditClick: (Task) -> Unit     // NEW
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(TaskDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TaskViewHolder(
        private val binding: ItemTaskCardBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(task: Task) {
            binding.apply {
                // Task title and description
                tvTaskTitle.text = task.title
                tvTaskDescription.text = task.description ?: "No description"
                tvTaskDescription.visibility = if (task.description.isNullOrBlank()) {
                    View.GONE
                } else {
                    View.VISIBLE
                }

                // Priority indicator
                when (task.priority) {
                    TaskPriority.HIGH -> {
                        viewPriorityIndicator.setBackgroundColor(Color.parseColor("#EF4444"))
                        tvPriority.text = "HIGH"
                        tvPriority.setTextColor(Color.parseColor("#EF4444"))
                    }
                    TaskPriority.MEDIUM -> {
                        viewPriorityIndicator.setBackgroundColor(Color.parseColor("#F59E0B"))
                        tvPriority.text = "MEDIUM"
                        tvPriority.setTextColor(Color.parseColor("#F59E0B"))
                    }
                    TaskPriority.LOW -> {
                        viewPriorityIndicator.setBackgroundColor(Color.parseColor("#10B981"))
                        tvPriority.text = "LOW"
                        tvPriority.setTextColor(Color.parseColor("#10B981"))
                    }
                }

                // Assignee - NOW CLICKABLE
                if (task.assigneeId != null) {
                    tvAssignee.visibility = View.VISIBLE
                    tvAssignee.text = "👤 ${task.assigneeName ?: "Assigned"}"
                    tvAssignee.setTextColor(Color.parseColor("#6366F1"))
                } else {
                    tvAssignee.visibility = View.VISIBLE
                    tvAssignee.text = "Unassigned - Tap to assign"
                    tvAssignee.setTextColor(Color.parseColor("#9CA3AF"))
                }

                // Make assignee clickable
                tvAssignee.setOnClickListener {
                    onAssignClick(task)
                }

                // Due date
                if (task.dueDate != null) {
                    tvDueDate.visibility = View.VISIBLE
                    val dateFormat = SimpleDateFormat("MMM dd", Locale.getDefault())
                    tvDueDate.text = "📅 ${dateFormat.format(Date(task.dueDate))}"

                    // Highlight overdue tasks
                    if (task.dueDate < System.currentTimeMillis() && task.status != TaskStatus.DONE) {
                        tvDueDate.setTextColor(Color.parseColor("#EF4444"))
                    }
                } else {
                    tvDueDate.visibility = View.GONE
                }

                // Click listeners
                root.setOnClickListener {
                    onEditClick(task)  // CHANGED: Click now opens edit
                }

                root.setOnLongClickListener {
                    onTaskLongClick(task)
                    true
                }

                // Status change buttons
                btnMoveNext.setOnClickListener {
                    val nextStatus = when (task.status) {
                        TaskStatus.TODO -> TaskStatus.IN_PROGRESS
                        TaskStatus.IN_PROGRESS -> TaskStatus.REVIEW
                        TaskStatus.REVIEW -> TaskStatus.DONE
                        TaskStatus.DONE -> TaskStatus.DONE
                    }
                    if (nextStatus != task.status) {
                        onStatusChange(task.id, nextStatus)
                    }
                }

                btnMovePrev.setOnClickListener {
                    val prevStatus = when (task.status) {
                        TaskStatus.TODO -> TaskStatus.TODO
                        TaskStatus.IN_PROGRESS -> TaskStatus.TODO
                        TaskStatus.REVIEW -> TaskStatus.IN_PROGRESS
                        TaskStatus.DONE -> TaskStatus.REVIEW
                    }
                    if (prevStatus != task.status) {
                        onStatusChange(task.id, prevStatus)
                    }
                }

                // Show/hide movement buttons
                btnMovePrev.visibility = if (task.status == TaskStatus.TODO) View.GONE else View.VISIBLE
                btnMoveNext.visibility = if (task.status == TaskStatus.DONE) View.GONE else View.VISIBLE
            }
        }
    }

    class TaskDiffCallback : DiffUtil.ItemCallback<Task>() {
        override fun areItemsTheSame(oldItem: Task, newItem: Task): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Task, newItem: Task): Boolean {
            return oldItem == newItem
        }
    }
}