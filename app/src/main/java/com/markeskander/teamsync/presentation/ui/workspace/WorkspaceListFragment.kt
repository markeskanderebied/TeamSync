package com.markeskander.teamsync.presentation.ui.workspace

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import com.markeskander.teamsync.databinding.FragmentWorkspaceListBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class WorkspaceListFragment : Fragment() {

    private var _binding: FragmentWorkspaceListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: WorkspaceViewModel by viewModels()
    private lateinit var adapter: WorkspaceAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWorkspaceListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupListeners()
        observeState()
        observeEffects()
    }

    private fun setupRecyclerView() {
        adapter = WorkspaceAdapter(
            onWorkspaceClick = { workspace ->
                viewModel.onEvent(WorkspaceEvent.SelectWorkspace(workspace))
            },
            onInviteCodeClick = { inviteCode ->
                copyToClipboard(inviteCode)
                Toast.makeText(context, "Invite code copied!", Toast.LENGTH_SHORT).show()
            }
        )

        binding.rvWorkspaces.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@WorkspaceListFragment.adapter
        }
    }

    private fun setupListeners() {
        binding.fabCreate.setOnClickListener {
            showCreateDialog()
        }

        // NEW: Add menu for join workspace
        binding.toolbar.inflateMenu(R.menu.menu_workspace_list)
        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_join_workspace -> {
                    showJoinDialog()
                    true
                }
                else -> false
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
                        is WorkspaceEffect.NavigateToWorkspaceDetail -> {
                            val workspace = viewModel.state.value.workspaces.find { it.id == effect.workspaceId }
                            workspace?.let {
                                val bundle = Bundle().apply {
                                    putSerializable("workspace", it as java.io.Serializable)
                                }
                                findNavController().navigate(
                                    R.id.action_workspaceList_to_workspaceDetail,
                                    bundle
                                )
                            }
                            viewModel.consumeEffect()
                        }
                        is WorkspaceEffect.ShowToast -> {
                            Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                            viewModel.consumeEffect()
                        }
                        is WorkspaceEffect.CloseDialog -> {
                            viewModel.consumeEffect()
                        }
                        null -> {}
                    }
                }
            }
        }
    }

    private fun updateUI(state: WorkspaceState) {
        binding.apply {
            progressBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE

            if (state.workspaces.isEmpty() && !state.isLoading) {
                llEmptyState.visibility = View.VISIBLE
                rvWorkspaces.visibility = View.GONE
            } else {
                llEmptyState.visibility = View.GONE
                rvWorkspaces.visibility = View.VISIBLE
                adapter.submitList(state.workspaces)
            }
        }
    }

    private fun showCreateDialog() {
        val dialog = CreateWorkspaceDialogFragment { name, description ->
            viewModel.onEvent(WorkspaceEvent.CreateWorkspace(name, description))
        }
        dialog.show(childFragmentManager, "CreateWorkspaceDialog")
    }

    private fun showJoinDialog() {
        val dialog = JoinWorkspaceDialogFragment { code ->
            viewModel.onEvent(WorkspaceEvent.JoinWorkspace(code))
        }
        dialog.show(childFragmentManager, "JoinWorkspaceDialog")
    }

    private fun copyToClipboard(text: String) {
        val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Invite Code", text)
        clipboard.setPrimaryClip(clip)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
