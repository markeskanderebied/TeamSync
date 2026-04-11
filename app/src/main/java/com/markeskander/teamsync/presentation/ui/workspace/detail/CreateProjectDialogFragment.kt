package com.markeskander.teamsync.presentation.ui.workspace.detail

import android.app.Dialog
import android.graphics.Color
import android.os.Bundle
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.google.android.material.textfield.TextInputLayout
import com.markeskander.teamsync.R

class CreateProjectDialogFragment(
    private val onCreateClicked: (name: String, description: String?, color: String) -> Unit
) : DialogFragment() {

    private val projectColors = listOf(
        "#6366F1", // Indigo
        "#EF4444", // Red
        "#10B981", // Green
        "#F59E0B", // Amber
        "#8B5CF6", // Purple
        "#EC4899", // Pink
        "#06B6D4", // Cyan
        "#F97316"  // Orange
    )

    private var selectedColor = projectColors[0]

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val view = layoutInflater.inflate(R.layout.dialog_create_project, null)

        val tilName = view.findViewById<TextInputLayout>(R.id.tilProjectName)
        val etName = view.findViewById<EditText>(R.id.etProjectName)
        val tilDescription = view.findViewById<TextInputLayout>(R.id.tilProjectDescription)
        val etDescription = view.findViewById<EditText>(R.id.etProjectDescription)

        return AlertDialog.Builder(requireContext())
            .setTitle("Create Project")
            .setView(view)
            .setPositiveButton("Create") { _, _ ->
                val name = etName.text.toString()
                val description = etDescription.text.toString().takeIf { it.isNotBlank() }

                if (name.isBlank()) {
                    tilName.error = "Name is required"
                    return@setPositiveButton
                }

                onCreateClicked(name, description, selectedColor)
            }
            .setNegativeButton("Cancel", null)
            .create()
    }
}