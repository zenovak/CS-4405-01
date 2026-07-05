package com.zenovak.issuetracker.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.zenovak.issuetracker.db.entity.IssueTracker
import com.zenovak.issuetracker.db.entity.SyncStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface IssueDao {
    @Query("SELECT * FROM issues WHERE syncStatus != 'PENDING_DELETE' ORDER BY createdAt DESC")
    fun observeAllIssues(): Flow<List<IssueTracker>>

    @Query("SELECT * FROM issues WHERE localId = :id")
    suspend fun getById(id: Long): IssueTracker?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(issue: IssueTracker): Long

    @Update
    suspend fun update(issue: IssueTracker)

    @Query("UPDATE issues SET syncStatus = 'PENDING_DELETE' WHERE localId = :id")
    suspend fun markForDeletion(id: Long)

    @Delete
    suspend fun hardDelete(issue: IssueTracker)

    @Query("SELECT * FROM issues WHERE syncStatus != 'SYNCED'")
    suspend fun getPendingSync(): List<IssueTracker>

    @Query("UPDATE issues SET syncStatus = :status, syncAttempts = syncAttempts + 1 WHERE localId = :id")
    suspend fun updateSyncStatus(id: Long, status: SyncStatus)
}