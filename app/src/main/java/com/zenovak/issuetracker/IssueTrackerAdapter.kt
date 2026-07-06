package com.zenovak.issuetracker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.zenovak.issuetracker.db.entity.IssueTracker

class IssueTrackerAdapter(
    private var issues: List<IssueTracker>,
    private val onItemClick: (IssueTracker) -> Unit,
    private val onDeleteClick: (IssueTracker) -> Unit
) : RecyclerView.Adapter<IssueTrackerAdapter.IssueViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): IssueViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.issue, parent, false)

        return IssueViewHolder(view)
    }

    override fun onBindViewHolder(holder: IssueViewHolder, position: Int) {
        val issue = issues[position]

        holder.title.text = issue.title
        holder.priority.text = issue.priority.name

        holder.itemView.setOnClickListener { onItemClick(issue) }
//        holder.deleteButton?.setOnClickListener { onDeleteClick(issue) }
    }

    override fun getItemCount(): Int {
        return issues.size
    }

    // Called by the Activity whenever the Flow emits a new list
    fun updateIssues(newIssues: List<IssueTracker>) {
        issues = newIssues
        notifyDataSetChanged()
    }

    class IssueViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title = itemView.findViewById<TextView>(R.id.issueTitle)
        val priority = itemView.findViewById<TextView>(R.id.issuePriority)
        // Nullable — only needed if you've added a delete icon/button to issue.xml
//        val deleteButton = itemView.findViewById<View?>(R.id.deleteButton)
    }
}