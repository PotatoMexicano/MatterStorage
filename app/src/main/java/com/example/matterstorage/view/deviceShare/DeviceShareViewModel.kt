package com.example.matterstorage.view.deviceShare

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.matterstorage.navigation.DeviceShare
import com.example.matterstorage.domain.dto.DeviceItem
import com.example.matterstorage.data.repository.DeviceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class DeviceShareViewModel @Inject constructor(
    savedStateHandler: SavedStateHandle,
    repository: DeviceRepository
) : ViewModel() {
    private val deviceId: String = savedStateHandler.toRoute<DeviceShare>().deviceId

    val device: StateFlow<DeviceItem?> =
        repository.devices.map { list -> list.find { it.id == deviceId } }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000), null
        )
}