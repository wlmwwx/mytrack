package com.example.trackrecorder.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [Track::class, LocationPoint::class, Annotation::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun trackDao(): TrackDao
}
