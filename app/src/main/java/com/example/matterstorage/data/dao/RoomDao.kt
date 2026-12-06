package com.example.matterstorage.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.matterstorage.domain.models.RoomEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RoomDao {

    @Query("SELECT name from rooms ORDER BY name COLLATE NOCASE")
    fun observeNames(): Flow<List<String>>

    @Query("SELECT * FROM rooms WHERE name = :name COLLATE NOCASE LIMIT 1")
    suspend fun findByName(name: String): RoomEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(room: RoomEntity)

    @Query("""
        DELETE FROM rooms
        WHERE id NOT IN (SELECT room_id FROM devices WHERE room_id IS NOT NULL)
    """)
    suspend fun deleteUnused()

}