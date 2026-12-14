package com.kharisma.campusconnect.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [AnnouncementEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun announcementDao(): AnnouncementDao
}
