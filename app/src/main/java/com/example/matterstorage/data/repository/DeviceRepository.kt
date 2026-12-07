package com.example.matterstorage.data.repository

import com.example.matterstorage.data.dao.DeviceDao
import com.example.matterstorage.data.dao.RoomDao
import com.example.matterstorage.domain.dto.DeviceItem
import com.example.matterstorage.domain.dto.Ecosystem
import com.example.matterstorage.domain.models.DeviceEntity
import com.example.matterstorage.domain.models.DeviceWithRoom
import com.example.matterstorage.domain.models.RoomEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeviceRepository @Inject constructor(
    private val deviceDao: DeviceDao,
    private val roomDao: RoomDao,
    appScope: CoroutineScope
) {

    fun observeDevices(): Flow<List<DeviceItem>> =
        deviceDao.observeAll().map { rows -> rows.map { it.toItem() } }

    val devices: StateFlow<List<DeviceItem>> =
        deviceDao.observeAll().map { rows -> rows.map { it.toItem() } }.stateIn(
            appScope,
            SharingStarted.Eagerly, emptyList()
        )

    val brandNames: StateFlow<List<String>> = deviceDao.observeBrands().stateIn(
        appScope,
        SharingStarted.Eagerly, emptyList()
    )

    val modelNames: StateFlow<List<String>> = deviceDao.observeModels().stateIn(
        appScope,
        SharingStarted.Eagerly, emptyList()
    )

    val roomNames: StateFlow<List<String>> = roomDao.observeNames().stateIn(
        appScope,
        SharingStarted.Eagerly, emptyList()
    )

    suspend fun getById(id: String): DeviceItem? = deviceDao.getById(id)?.toItem()
    suspend fun add(device: DeviceItem) = save(device)
    suspend fun update(device: DeviceItem) = save(device)

    suspend fun delete(id: String) {
        deviceDao.deleteById(id)
        roomDao.deleteUnused()
    }

    private suspend fun save(item: DeviceItem) {
        val roomId = item.roomName?.let { findOrCreateRoom(it) }

        deviceDao.upsert(item.toEntity(roomId))

        roomDao.deleteUnused()
    }

    suspend fun findDuplicateName(qrPayload: String, excludedId: String): String? =
        deviceDao.findNamesByQr(qrPayload.trim(), excludedId)

    private suspend fun findOrCreateRoom(name: String): String {
        roomDao.findByName(name)?.let { return it.id }
        val room = RoomEntity(name = name)
        roomDao.insert(room)
        return room.id
    }
}

private fun DeviceWithRoom.toItem() = DeviceItem(
    id = device.id,
    name = device.name,
    iconKey = device.iconKey,
    roomName = roomName,
    brand = device.brand,
    model = device.model,
    qrPayload = device.qrPayload,
    manualCode = device.manualCode,
    notes = device.notes,
    ecosystems = device.ecosystem.toEcosystem()
)

private fun DeviceItem.toEntity(roomId: String?) = DeviceEntity(
    id = id,
    name = name,
    roomId = roomId,
    iconKey = iconKey,
    brand = brand,
    model = model,
    qrPayload = qrPayload,
    manualCode = manualCode,
    notes = notes,
    ecosystem = ecosystems.toColumn()
)

private fun List<Ecosystem>.toColumn(): String? =
    if (isEmpty()) null else joinToString(",") { it.key }

private fun String?.toEcosystem(): List<Ecosystem> =
    this?.split(",")?.mapNotNull { Ecosystem.fromKey(it.trim()) }.orEmpty()