package com.zenovak.issuetracker

import android.app.Dialog
import android.content.DialogInterface
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.zenovak.issuetracker.db.entity.IssueStatus
import com.zenovak.issuetracker.db.entity.IssueTracker
import com.zenovak.issuetracker.db.entity.Priority
import kotlinx.coroutines.launch

class IssueDialogFragment : DialogFragment() {

    // Scoped to the Activity, so it's the SAME instance the list screen uses
    private val viewModel: IssueViewModel by activityViewModels { IssueViewModelFactory(requireContext()) }

    private var editingIssue: IssueTracker? = null

    companion object {
        const val TAG = "IssueDialog"
        private const val ARG_ISSUE_ID = "issue_id"

        // null id = "create" mode, non-null = "edit" mode
        fun newInstance(issueId: Long? = null): IssueDialogFragment {
            return IssueDialogFragment().apply {
                arguments = Bundle().apply {
                    issueId?.let { putLong(ARG_ISSUE_ID, it) }
                }
            }
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val view = layoutInflater.inflate(R.layout.issue_dialog, null)

        val titleInput = view.findViewById<EditText>(R.id.title)
        val descInput = view.findViewById<EditText>(R.id.description)
        val prioritySpinner = view.findViewById<Spinner>(R.id.issuePrioritySpinner)
        val statusSpinner = view.findViewById<Spinner>(R.id.statusSpinner)

        context?.let {
            ArrayAdapter(
                it,
                android.R.layout.simple_spinner_item,
                Priority.entries
            )
        }.also { adapter ->
            // Specify the layout to use when the list of choices appears.
            adapter?.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            // Apply the adapter to the spinner.
            prioritySpinner.adapter = adapter
        }

        val issueId = arguments?.getLong(ARG_ISSUE_ID)?.takeIf { it != 0L }

        // Edit mode: pre-fill fields
        issueId?.let { id ->
            lifecycleScope.launch {
                editingIssue = viewModel.getIssueById(id)
                editingIssue?.let {
                    titleInput.setText(it.title)
                    descInput.setText(it.description)
                    prioritySpinner.setSelection(Priority.entries.indexOf(it.priority))
                    statusSpinner.setSelection(IssueStatus.entries.indexOf(it.status))
                }
            }
        }

        return AlertDialog.Builder(requireActivity())
            .setTitle(if (issueId == null) "New Issue" else "Edit Issue")
            .setView(view)
            .setPositiveButton("Save") { _, _ ->
                val title = titleInput.text.toString()
                val description = descInput.text.toString()
                val priority = Priority.entries[prioritySpinner.selectedItemPosition]
                val status = IssueStatus.entries[statusSpinner.selectedItemPosition]

                if (editingIssue != null) {
                    viewModel.editIssue(editingIssue!!, title, description, priority, status,requireContext())
                } else {
                    viewModel.submitIssue(title, description, priority, requireContext())
                }
            }
            .setNegativeButton("Cancel", null)
            .create()
    }
}