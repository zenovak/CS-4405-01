package com.zenovak.issuetracker.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "issues")
data class IssueTracker(
    @PrimaryKey(autoGenerate = true) val localId: Long = 0,
    val remoteId: String? = null,
    val title: String,
    val description: String,
    val priority: Priority,
    val status: IssueStatus,
    val createdAt: Long,
    val updatedAt: Long,
    val syncStatus: SyncStatus,
    val syncAttempts: Int = 0
)

enum class Priority { LOW, MEDIUM, HIGH, CRITICAL }
enum class IssueStatus { OPEN, IN_PROGRESS, RESOLVED, CLOSED }
enum class SyncStatus { SYNCED, PENDING_CREATE, PENDING_UPDATE, PENDING_DELETE, FAILED }
