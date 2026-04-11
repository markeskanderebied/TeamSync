package com.markeskander.teamsync.presentation.ui.workspace

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.markeskander.teamsync.databinding.ItemWorkspaceBinding
import com.markeskander.teamsync.domain.entities.Workspace

class WorkspaceAdapter(
    private val onWorkspaceClick: (Workspace) -> Unit,
    private val onInviteCodeClick: (String) -> Unit
) : ListAdapter<Workspace, WorkspaceAdapter.WorkspaceViewHolder>(WorkspaceDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WorkspaceViewHolder {
        val binding = ItemWorkspaceBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return WorkspaceViewHolder(binding)
    }

    override fun onBindViewHolder(holder: WorkspaceViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class WorkspaceViewHolder(
        private val binding: ItemWorkspaceBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(workspace: Workspace) {
            binding.apply {
                tvWorkspaceName.text = workspace.name
                tvWorkspaceDescription.text = workspace.description ?: "No description"
                tvMemberCount.text = "${workspace.memberIds.size} members"
                tvInviteCode.text = "CODE: ${workspace.inviteCode}"

                root.setOnClickListener {
                    onWorkspaceClick(workspace)
                }

                tvInviteCode.setOnClickListener {
                    onInviteCodeClick(workspace.inviteCode)
                }
            }
        }
    }

    class WorkspaceDiffCallback : DiffUtil.ItemCallback<Workspace>() {
        override fun areItemsTheSame(oldItem: Workspace, newItem: Workspace): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Workspace, newItem: Workspace): Boolean {
            return oldItem == newItem
        }
    }
}
