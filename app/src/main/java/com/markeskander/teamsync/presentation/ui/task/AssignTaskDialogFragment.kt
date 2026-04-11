package com.markeskander.teamsync.presentation.ui.task

import android.app.Dialog
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.markeskander.teamsync.domain.entities.WorkspaceMember

class AssignTaskDialogFragment(
    private val members: List<WorkspaceMember>,
    private val currentAssigneeId: String?,
    private val onAssignSelected: (memberId: String) -> Unit
) : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val memberNames = members.map { it.displayName }.toTypedArray()
        val memberIds = members.map { it.userId }

        // Find current selection
        val currentSelection = currentAssigneeId?.let { id ->
            memberIds.indexOf(id)
        } ?: -1

        return AlertDialog.Builder(requireContext())
            .setTitle("Assign Task To")
            .setSingleChoiceItems(memberNames, currentSelection) { dialog, which ->
                onAssignSelected(memberIds[which])
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .setNeutralButton("Unassign") { _, _ ->
                onAssignSelected("")  // Empty string = unassign
            }
            .create()
    }
}
