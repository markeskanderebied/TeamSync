package com.markeskander.teamsync.presentation.ui.workspace

import android.app.Dialog
import android.os.Bundle
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.google.android.material.textfield.TextInputLayout
import com.markeskander.teamsync.R

class JoinWorkspaceDialogFragment(
    private val onJoinClicked: (inviteCode: String) -> Unit
) : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val view = layoutInflater.inflate(R.layout.dialog_join_workspace, null)

        val tilCode = view.findViewById<TextInputLayout>(R.id.tilInviteCode)
        val etCode = view.findViewById<EditText>(R.id.etInviteCode)

        return AlertDialog.Builder(requireContext())
            .setTitle("Join Workspace")
            .setMessage("Enter the invite code shared by your team")
            .setView(view)
            .setPositiveButton("Join") { _, _ ->
                val code = etCode.text.toString()

                if (code.isBlank()) {
                    tilCode.error = "Invite code is required"
                    return@setPositiveButton
                }

                onJoinClicked(code)
            }
            .setNegativeButton("Cancel", null)
            .create()
    }
}