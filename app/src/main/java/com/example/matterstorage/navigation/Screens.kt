package com.example.matterstorage.navigation

import kotlinx.serialization.Serializable

@Serializable
object Biometric

@Serializable
object Home

@Serializable
object AddDevice

@Serializable
data class EditDevice(val deviceId: String)

@Serializable
object Settings

@Serializable
data class AddDeviceDetails(val qrPayload: String? = null)

@Serializable
data class DeviceDetails(val deviceId: String)

@Serializable
data class DeviceShare(val deviceId: String)