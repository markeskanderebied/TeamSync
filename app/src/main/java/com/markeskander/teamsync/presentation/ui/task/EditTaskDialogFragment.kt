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
import com.markeskander.teamsync.domain.entities.Task
import com.markeskander.teamsync.domain.entities.TaskPriority
import java.text.SimpleDateFormat
import java.util.*

class EditTaskDialogFragment(
    private val task: Task,
    private val onSaveClicked: (
        title: String,
        description: String?,
        priority: TaskPriority,
        dueDate: Long?
    ) -> Unit
) : DialogFragment() {

    private var selectedDueDate: Long? = task.dueDate

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val view = layoutInflater.inflate(R.layout.dialog_create_task, null)

        val tilTitle = view.findViewById<TextInputLayout>(R.id.tilTaskTitle)
        val etTitle = view.findViewById<EditText>(R.id.etTaskTitle)
        val tilDescription = view.findViewById<TextInputLayout>(R.id.tilTaskDescription)
        val etDescription = view.findViewById<EditText>(R.id.etTaskDescription)
        val spinnerPriority = view.findViewById<Spinner>(R.id.spinnerPriority)
        val btnSelectDueDate = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnSelectDueDate)

        // PRE-FILL with existing task data
        etTitle.setText(task.title)
        etDescription.setText(task.description ?: "")

        // Setup priority spinner
        val priorities = arrayOf("Low", "Medium", "High")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, priorities)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerPriority.adapter = adapter

        // Set current priority
        val priorityPosition = when (task.priority) {
            TaskPriority.LOW -> 0
            TaskPriority.MEDIUM -> 1
            TaskPriority.HIGH -> 2
        }
        spinnerPriority.setSelection(priorityPosition)

        // Set current due date
        if (task.dueDate != null) {
            val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            btnSelectDueDate.text = "Due: ${dateFormat.format(Date(task.dueDate))}"
        }

        // Due date picker
        btnSelectDueDate.setOnClickListener {
            showDatePicker(btnSelectDueDate)
        }

        return AlertDialog.Builder(requireContext())
            .setTitle("Edit Task")
            .setView(view)
            .setPositiveButton("Save") { _, _ ->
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

                onSaveClicked(title, description, priority, selectedDueDate)
            }
            .setNegativeButton("Cancel", null)
            .create()
    }

    private fun showDatePicker(button: com.google.android.material.button.MaterialButton) {
        val calendar = Calendar.getInstance()
        if (selectedDueDate != null) {
            calendar.timeInMillis = selectedDueDate!!
        }

        val picker = DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth)
                selectedDueDate = calendar.timeInMillis

                val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                button.text = "Due: ${dateFormat.format(Date(selectedDueDate!!))}"
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        picker.datePicker.minDate = System.currentTimeMillis()
        picker.show()
    }
}