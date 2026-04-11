// File: presentation/ui/task/CreateTaskDialogFragment.kt
package com.markeskander.teamsync.presentation.ui.task

import android.app.DatePickerDialog
import android.app.Dialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.google.android.material.textfield.TextInputLayout
import com.markeskander.teamsync.R
import com.markeskander.teamsync.domain.entities.TaskPriority
import java.util.*

class CreateTaskDialogFragment(
    private val onCreateClicked: (
        title: String,
        description: String?,
        priority: TaskPriority,
        assigneeId: String?,
        dueDate: Long?
    ) -> Unit
) : DialogFragment() {

    private var selectedDueDate: Long? = null

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val view = layoutInflater.inflate(R.layout.dialog_create_task, null)

        val tilTitle = view.findViewById<TextInputLayout>(R.id.tilTaskTitle)
        val etTitle = view.findViewById<EditText>(R.id.etTaskTitle)
        val tilDescription = view.findViewById<TextInputLayout>(R.id.tilTaskDescription)
        val etDescription = view.findViewById<EditText>(R.id.etTaskDescription)
        val spinnerPriority = view.findViewById<Spinner>(R.id.spinnerPriority)
        val btnSelectDueDate = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnSelectDueDate)

        // Setup priority spinner
        val priorities = arrayOf("Low", "Medium", "High")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, priorities)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerPriority.adapter = adapter
        spinnerPriority.setSelection(1) // Default to Medium

        // Due date picker
        btnSelectDueDate.setOnClickListener {
            showDatePicker()
        }

        return AlertDialog.Builder(requireContext())
            .setTitle("Create Task")
            .setView(view)
            .setPositiveButton("Create") { _, _ ->
                val title = etTitle.text.toString()
                val description = etDescription.text.toString().takeIf { it.isNotBlank() }

                if (title.isBlank()) {
                    tilTitle.error = "Title is required"
                    return@setPositiveButton
                }

                val priority = when (spinnerPriority.selectedItemPosition) {
                    0 -> TaskPriority.LOW
                    1 -> TaskPriority.MEDIUM
                    2 -> TaskPriority.HIGH
                    else -> TaskPriority.MEDIUM
                }

                onCreateClicked(title, description, priority, null, selectedDueDate)
            }
            .setNegativeButton("Cancel", null)
            .create()
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val picker = DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth)
                selectedDueDate = calendar.timeInMillis

                // Update button text
                view?.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnSelectDueDate)?.apply {
                    text = "Due: ${month + 1}/$dayOfMonth/$year"
                }
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        picker.datePicker.minDate = System.currentTimeMillis()
        picker.show()
    }
}