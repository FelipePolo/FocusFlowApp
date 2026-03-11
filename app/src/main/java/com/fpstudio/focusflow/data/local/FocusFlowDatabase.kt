package com.fpstudio.focusflow.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [FocusSessionEntity::class], version = 1, exportSchema = false)
abstract class FocusFlowDatabase : RoomDatabase() {
    abstract val focusSessionDao: FocusSessionDao
    
    companion object {
        const val DATABASE_NAME = "focus_flow_db"
    }
}
