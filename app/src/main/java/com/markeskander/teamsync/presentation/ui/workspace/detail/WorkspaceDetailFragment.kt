package com.markeskander.teamsync.presentation.ui.workspace.detail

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
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.tabs.TabLayout
import com.markeskander.teamsync.R
import com.markeskander.teamsync.databinding.FragmentWorkspaceDetailBinding
import com.markeskander.teamsync.domain.entities.Workspace
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class WorkspaceDetailFragment : Fragment() {

    private var _binding: FragmentWorkspaceDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: WorkspaceDetailViewModel by viewModels()

    private lateinit var projectAdapter: ProjectAdapter
    private lateinit var memberAdapter: MemberAdapter

    // Get workspace from arguments
    private var workspace: Workspace? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWorkspaceDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Get workspace from Safe Args or arguments bundle
        workspace = arguments?.getSerializable("workspace") as? Workspace

        workspace?.let {
            viewModel.onEvent(WorkspaceDetailEvent.LoadWorkspace(it))
            setupUI(it)
        }

        setupRecyclerViews()
        setupListeners()
        observeState()
        observeEffects()

    }

    private fun setupUI(workspace: Workspace) {
        binding.apply {
            toolbar.title = workspace.name
            tvWorkspaceDescription.text = workspace.description ?: "No description"
            tvMemberCount.text = "${workspace.memberIds.size} members"
            tvInviteCode.text = "CODE: ${workspace.inviteCode}"
        }
    }

    private fun setupRecyclerViews() {
        // Project adapter
        projectAdapter = ProjectAdapter(
            onProjectClick = { project ->
                val workspace = viewModel.state.value.workspace  // Get workspace
                val bundle = Bundle().apply {
                    putSerializable("project", project as java.io.Serializable)
                    putSerializable("workspace", workspace as java.io.Serializable)  // ADD THIS
                }
                findNavController().navigate(
                    R.id.action_workspaceDetail_to_taskBoard,
                    bundle
                )
            },
            onProjectLongClick = { project ->
                showDeleteProjectDialog(project.id, project.name)
            }
        )

        binding.rvProjects.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = projectAdapter
        }

        // Member adapter
        memberAdapter = MemberAdapter()

        binding.rvMembers.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = memberAdapter
        }
    }

    private fun setupListeners() {
        binding.apply {
            // Back button
            toolbar.setNavigationOnClickListener {
                findNavController().navigateUp()
            }

            // Menu items
            toolbar.setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    R.id.action_leave_workspace -> {
                        showLeaveWorkspaceDialog()
                        true
                    }
                    else -> false
                }
            }

            // Invite code copy
            tvInviteCode.setOnClickListener {
                workspace?.let { ws ->
                    copyToClipboard(ws.inviteCode)
                    Toast.makeText(context, "Invite code copied!", Toast.LENGTH_SHORT).show()
                }
            }

            // Create project button
            fabCreateProject.setOnClickListener {
                showCreateProjectDialog()
            }

            // Tab selection
            tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
                override fun onTabSelected(tab: TabLayout.Tab?) {
                    when (tab?.position) {
                        0 -> showProjectsTab()
                        1 -> showMembersTab()
                    }
                }
                override fun onTabUnselected(tab: TabLayout.Tab?) {}
                override fun onTabReselected(tab: TabLayout.Tab?) {}
            })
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
                        is WorkspaceDetailEffect.NavigateToProject -> {
                            Toast.makeText(context, "Navigate to project", Toast.LENGTH_SHORT).show()
                            viewModel.consumeEffect()
                        }
                        is WorkspaceDetailEffect.ShowToast -> {
                            Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                            viewModel.consumeEffect()
                        }
                        is WorkspaceDetailEffect.NavigateBack -> {
                            findNavController().navigateUp()
                            viewModel.consumeEffect()
                        }
                        is WorkspaceDetailEffect.CloseDialog -> {
                            viewModel.consumeEffect()
                        }
                        null -> {}
                    }
                }
            }
        }
    }

    private fun updateUI(state: WorkspaceDetailState) {
        binding.apply {
            progressBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE

            // 1. Update the adapters with the new data
            projectAdapter.submitList(state.projects)
            memberAdapter.submitList(state.members)

            // 2. Get the currently selected tab
            val selectedTabPosition = tabLayout.selectedTabPosition

            // 3. Call the correct show/hide function based on the tab
            if (selectedTabPosition == 0) {
                // We're on the projects tab.
                // This function will correctly check adapter item counts
                // AND ensure the members list stays hidden.
                showProjectsTab()
            } else {
                // We're on the members tab.
                showMembersTab()
            }
        }
    }

    private fun showProjectsTab() {
        binding.apply {
            rvProjects.visibility = View.VISIBLE
            llEmptyProjects.visibility = if (projectAdapter.itemCount == 0) View.VISIBLE else View.GONE
            rvMembers.visibility = View.GONE
            llEmptyMembers.visibility = View.GONE
            fabCreateProject.show()
        }
    }

    private fun showMembersTab() {
        binding.apply {
            rvProjects.visibility = View.GONE
            llEmptyProjects.visibility = View.GONE
            rvMembers.visibility = View.VISIBLE
            llEmptyMembers.visibility = if (memberAdapter.itemCount == 0) View.VISIBLE else View.GONE
            fabCreateProject.hide()
        }
    }

    private fun showCreateProjectDialog() {
        val dialog = CreateProjectDialogFragment { name, description, color ->
            viewModel.onEvent(WorkspaceDetailEvent.CreateProject(name, description, color))
        }
        dialog.show(childFragmentManager, "CreateProjectDialog")
    }

    private fun showDeleteProjectDialog(projectId: String, projectName: String) {
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Delete Project")
            .setMessage("Delete \"$projectName\"? All tasks will be lost.")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.onEvent(WorkspaceDetailEvent.DeleteProject(projectId))
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showLeaveWorkspaceDialog() {
        val workspace = workspace ?: return

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Leave Workspace")
            .setMessage("Leave \"${workspace.name}\"? You'll need an invite code to rejoin.")
            .setPositiveButton("Leave") { _, _ ->
                viewModel.onEvent(WorkspaceDetailEvent.LeaveWorkspace)
            }
            .setNegativeButton("Cancel", null)
            .show()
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