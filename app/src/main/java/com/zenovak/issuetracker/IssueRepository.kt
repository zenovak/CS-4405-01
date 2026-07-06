package com.zenovak.issuetracker

import com.zenovak.issuetracker.db.api.IssueApiService
import com.zenovak.issuetracker.db.dao.IssueDao
import com.zenovak.issuetracker.db.entity.IssueStatus
import com.zenovak.issuetracker.db.entity.IssueTracker
import com.zenovak.issuetracker.db.entity.Priority
import com.zenovak.issuetracker.db.entity.SyncStatus
import kotlinx.coroutines.flow.Flow

class IssueRepository(
    private val dao: IssueDao,
    private val api: IssueApiService
) {
    fun observeIssues(): Flow<List<IssueTracker>> = dao.observeAllIssues()

    suspend fun createIssue(title: String, description: String, priority: Priority) {
        val now = System.currentTimeMillis()
        dao.insert(
            IssueTracker(
                title = title,
                description = description,
                priority = priority,
                status = IssueStatus.OPEN,
                createdAt = now,
                updatedAt = now,
                syncStatus = SyncStatus.PENDING_CREATE
            )
        )
        // Caller triggers WorkManager sync after this returns
    }

    suspend fun getIssueById(id: Long): IssueTracker? {
        return dao.getById(id)
    }

    suspend fun updateIssue(issue: IssueTracker) {
        dao.update(issue.copy(updatedAt = System.currentTimeMillis(), syncStatus = SyncStatus.PENDING_UPDATE))
    }

    suspend fun deleteIssue(id: Long) {
        dao.markForDeletion(id)
    }

    /** Called by the sync worker. Pushes local pending changes, then pulls server state. */
    suspend fun syncPendingChanges(): Boolean {
        val pending = dao.getPendingSync()
        var allSucceeded = true

        for (issue in pending) {
            try {
                when (issue.syncStatus) {
                    SyncStatus.PENDING_CREATE -> {
                        val created = api.createIssue(issue.toDto())
                        dao.update(issue.copy(remoteId = created.id, syncStatus = SyncStatus.SYNCED))
                    }
                    SyncStatus.PENDING_UPDATE -> {
                        issue.remoteId?.let { api.updateIssue(it, issue.toDto()) }
                        dao.update(issue.copy(syncStatus = SyncStatus.SYNCED))
                    }
                    SyncStatus.PENDING_DELETE -> {
                        issue.remoteId?.let { api.deleteIssue(it) }
                        dao.hardDelete(issue)
                    }
                    else -> {}
                }
            } catch (e: Exception) {
                dao.updateSyncStatus(issue.localId, SyncStatus.FAILED)
                allSucceeded = false
            }
        }
        return allSucceeded
    }
}