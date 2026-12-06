package com.example.matterstorage.view.addDevice

data class AddDeviceOption(
    val title: String = "",
    val subTitle: String? = null,
    val icon: Int,
    val navigate: () -> Unit,
)