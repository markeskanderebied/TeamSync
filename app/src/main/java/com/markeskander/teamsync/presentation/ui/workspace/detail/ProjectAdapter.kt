package com.markeskander.teamsync.presentation.ui.workspace.detail

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.markeskander.teamsync.databinding.ItemProjectBinding
import com.markeskander.teamsync.domain.entities.Project

class ProjectAdapter(
    private val onProjectClick: (Project) -> Unit,
    private val onProjectLongClick: (Project) -> Unit
) : ListAdapter<Project, ProjectAdapter.ProjectViewHolder>(ProjectDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProjectViewHolder {
        val binding = ItemProjectBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ProjectViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProjectViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ProjectViewHolder(
        private val binding: ItemProjectBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(project: Project) {
            binding.apply {
                tvProjectName.text = project.name
                tvProjectDescription.text = project.description ?: "No description"
                tvTaskCount.text = "${project.taskCount} tasks"

                // Set project color indicator
                try {
                    viewColorIndicator.setBackgroundColor(Color.parseColor(project.color))
                } catch (e: Exception) {
                    viewColorIndicator.setBackgroundColor(Color.parseColor("#6366F1"))
                }

                root.setOnClickListener {
                    onProjectClick(project)
                }

                root.setOnLongClickListener {
                    onProjectLongClick(project)
                    true
                }
            }
        }
    }

    class ProjectDiffCallback : DiffUtil.ItemCallback<Project>() {
        override fun areItemsTheSame(oldItem: Project, newItem: Project): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Project, newItem: Project): Boolean {
            return oldItem == newItem
        }
    }
}

