package com.markeskander.teamsync.presentation.ui.workspace.detail

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.markeskander.teamsync.databinding.ItemMemberBinding
import com.markeskander.teamsync.domain.entities.WorkspaceMember

class MemberAdapter : ListAdapter<WorkspaceMember, MemberAdapter.MemberViewHolder>(MemberDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MemberViewHolder {
        val binding = ItemMemberBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MemberViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MemberViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class MemberViewHolder(
        private val binding: ItemMemberBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(member: WorkspaceMember) {
            binding.apply {
                tvMemberName.text = member.displayName
                tvMemberEmail.text = member.email
                tvMemberRole.text = member.role.name
            }
        }
    }

    class MemberDiffCallback : DiffUtil.ItemCallback<WorkspaceMember>() {
        override fun areItemsTheSame(oldItem: WorkspaceMember, newItem: WorkspaceMember): Boolean {
            return oldItem.userId == newItem.userId
        }

        override fun areContentsTheSame(oldItem: WorkspaceMember, newItem: WorkspaceMember): Boolean {
            return oldItem == newItem
        }
    }
}