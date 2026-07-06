package com.zenovak.issuetracker.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.zenovak.issuetracker.db.dao.IssueDao
import com.zenovak.issuetracker.db.entity.IssueTracker


@Database(version = 1, entities = [IssueTracker::class])
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase(){
    abstract fun issueDao(): IssueDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java, "issue_tracker_db"
                ).build().also { INSTANCE = it }
            }
    }
}