package com.zenovak.issuetracker

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.zenovak.issuetracker.db.AppDatabase
import com.zenovak.issuetracker.db.api.RetrofitInstance

class IssueViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val db = AppDatabase.getInstance(context)
        val repository = IssueRepository(db.issueDao(), RetrofitInstance.api)
        @Suppress("UNCHECKED_CAST")
        return IssueViewModel(repository) as T
    }
}