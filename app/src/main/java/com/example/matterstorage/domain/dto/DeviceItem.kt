package com.example.matterstorage.domain.dto

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.matterstorage.R

data class DeviceItem(
    val id: String,
    val name: String,
    val iconKey: String = "lightbulb",
    val roomName: String? = null,
    val brand: String? = null,
    val model: String? = null,
    val qrPayload: String = "",
    val manualCode: String? = null,
    val notes: String? = null,
    val ecosystems: List<Ecosystem> = emptyList(),
){
    override fun toString(): String = "DeviceItem(id=$id, name=$name)"
}

@Composable
fun DeviceItem.subtitle(): String = listOfNotNull(
    roomName ?: stringResource(R.string.common_noRoom_text),
    brand
).joinToString(" . ")