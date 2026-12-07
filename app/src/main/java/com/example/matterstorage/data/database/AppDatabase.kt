package com.example.matterstorage.data.database

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.matterstorage.data.dao.DeviceDao
import com.example.matterstorage.data.dao.RoomDao
import com.example.matterstorage.domain.models.DeviceEntity
import com.example.matterstorage.domain.models.RoomEntity

@Database(
    entities = [RoomEntity::class, DeviceEntity::class],
    version = 1,
    exportSchema = true,
    autoMigrations = [

    ]
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun deviceDao(): DeviceDao
    abstract fun roomDao(): RoomDao
}