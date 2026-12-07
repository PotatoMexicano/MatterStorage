package com.example.matterstorage.domain.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.matterstorage.domain.dto.Ecosystem

@Entity(
    tableName = "devices",
    foreignKeys = [
        ForeignKey(
            entity = RoomEntity::class,
            parentColumns = ["id"],
            childColumns = ["room_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("room_id")]
)
data class DeviceEntity(
    @PrimaryKey
    val id: String,

    val name: String,

    @ColumnInfo(name = "room_id")
    val roomId: String?,

    @ColumnInfo(name = "icon_key")
    val iconKey: String,

    val brand: String?,

    val model: String?,

    @ColumnInfo(name = "qr_payload")
    val qrPayload: String,

    @ColumnInfo(name = "manual_code")
    val manualCode: String?,

    @ColumnInfo(name = "ecosystem")
    val ecosystem: String? = null,

    val notes: String?
)