package com.example.matterstorage.data.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.matterstorage.domain.models.DeviceEntity
import com.example.matterstorage.domain.models.DeviceWithRoom
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceDao {
    @Query(
        """
        SELECT d.*, r.name AS roomName
        FROM devices d
        LEFT JOIN rooms r ON r.id = d.room_id
        ORDER BY r.name IS NULL, r.name COLLATE NOCASE, d.name COLLATE NOCASE
    """
    )
    fun observeAll(): Flow<List<DeviceWithRoom>>

    @Query("""
        SELECT brand FROM devices
        WHERE brand IS NOT NULL
        GROUP BY brand COLLATE NOCASE
        ORDER BY brand COLLATE NOCASE
    """)
    fun observeBrands(): Flow<List<String>>

    @Query("""
        SELECT model from devices
        WHERE model IS NOT NULL
        GROUP BY model COLLATE NOCASE
        ORDER BY model COLLATE NOCASE
    """)
    fun observeModels(): Flow<List<String>>

    @Query(
        """
        SELECT d.*, r.name as roomName
        FROM devices d
        LEFT JOIN rooms r ON r.id = d.room_id
        WHERE d.id = :id
    """
    )
    suspend fun getById(id: String): DeviceWithRoom?

    @Query("""
        SELECT name from devices
        WHERE qr_payload = :qrPayload COLLATE NOCASE AND id != :excludedId
        LIMIT 1
    """)
    suspend fun findNamesByQr(qrPayload: String, excludedId: String): String?

    @Upsert
    suspend fun upsert(device: DeviceEntity)

    @Query("DELETE FROM devices WHERE id = :id")
    suspend fun deleteById(id: String)
}