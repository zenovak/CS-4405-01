package com.zenovak.issuetracker

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zenovak.issuetracker.db.entity.IssueStatus
import com.zenovak.issuetracker.db.entity.IssueTracker
import com.zenovak.issuetracker.db.entity.Priority
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.collections.emptyList

class IssueViewModel(private val repository: IssueRepository) : ViewModel() {

    val issues = repository.observeIssues()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    suspend fun getIssueById(id: Long): IssueTracker? = repository.getIssueById(id)

    fun submitIssue(title: String, description: String, priority: Priority, context: Context) {
        viewModelScope.launch {
            repository.createIssue(title, description, priority)
            SyncWorker.enqueue(context)
        }
    }

    fun editIssue(existing: IssueTracker, title: String, description: String, priority: Priority, status: IssueStatus, context: Context) {
        viewModelScope.launch {
            repository.updateIssue(existing.copy(title = title, description = description, priority = priority, status = status))
            SyncWorker.enqueue(context)
        }
    }

    fun deleteIssue(id: Long, context: Context) {
        viewModelScope.launch {
            repository.deleteIssue(id)
            SyncWorker.enqueue(context)
        }
    }
}