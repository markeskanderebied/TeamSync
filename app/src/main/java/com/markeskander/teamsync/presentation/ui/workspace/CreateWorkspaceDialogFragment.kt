
package com.markeskander.teamsync.presentation.ui.workspace

import android.app.Dialog
import android.os.Bundle
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.google.android.material.textfield.TextInputLayout
import com.markeskander.teamsync.R

class CreateWorkspaceDialogFragment(
    private val onCreateClicked: (name: String, description: String?) -> Unit
) : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val view = layoutInflater.inflate(R.layout.dialog_create_workspace, null)

        val tilName = view.findViewById<TextInputLayout>(R.id.tilWorkspaceName)
        val etName = view.findViewById<EditText>(R.id.etWorkspaceName)
        val tilDescription = view.findViewById<TextInputLayout>(R.id.tilWorkspaceDescription)
        val etDescription = view.findViewById<EditText>(R.id.etWorkspaceDescription)

        return AlertDialog.Builder(requireContext())
            .setTitle("Create Workspace")
            .setView(view)
            .setPositiveButton("Create") { _, _ ->
                val name = etName.text.toString()
                val description = etDescription.text.toString().takeIf { it.isNotBlank() }

                if (name.isBlank()) {
                    tilName.error = "Name is required"
                    return@setPositiveButton
                }

                onCreateClicked(name, description)
            }
            .setNegativeButton("Cancel", null)
            .create()
    }
}