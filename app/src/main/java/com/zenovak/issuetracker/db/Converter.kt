package com.zenovak.issuetracker.db

import androidx.room.TypeConverter
import com.zenovak.issuetracker.db.entity.IssueStatus
import com.zenovak.issuetracker.db.entity.Priority
import com.zenovak.issuetracker.db.entity.SyncStatus

class Converters {
    @TypeConverter
    fun fromPriority(p: Priority) = p.name
    @TypeConverter fun toPriority(s: String) = Priority.valueOf(s)

    @TypeConverter fun fromStatus(s: IssueStatus) = s.name
    @TypeConverter fun toStatus(s: String) = IssueStatus.valueOf(s)

    @TypeConverter fun fromSyncStatus(s: SyncStatus) = s.name
    @TypeConverter fun toSyncStatus(s: String) = SyncStatus.valueOf(s)
}