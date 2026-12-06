package com.example.matterstorage.domain.models

import androidx.room.Embedded

data class DeviceWithRoom(
    @Embedded
    val device: DeviceEntity,

    val roomName: String?
)