package com.interview.baseapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.interview.baseapp.data.local.dao.ItemDao
import com.interview.baseapp.data.local.entity.ItemEntity

/**
 * Room database definition.
 * TODO: Add new entities and DAOs here as needed.
 */
@Database(
    entities = [ItemEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun itemDao(): ItemDao
}
