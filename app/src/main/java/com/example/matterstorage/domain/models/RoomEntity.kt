package com.example.matterstorage.domain.models

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "rooms",
    indices = [Index(value = ["name"], unique = true)]
)
data class RoomEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val name: String
)