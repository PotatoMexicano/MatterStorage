package com.example.matterstorage.view.deviceDetails

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.matterstorage.data.repository.DeviceRepository
import com.example.matterstorage.domain.dto.DeviceItem
import com.example.matterstorage.navigation.DeviceDetails
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DeviceDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: DeviceRepository
) : ViewModel() {
    private val deviceId: String = savedStateHandle.toRoute<DeviceDetails>().deviceId

    val device: StateFlow<DeviceItem?> =
        repository.devices.map { list -> list.find { it.id == deviceId } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun onDeleteConfirmed() {
        viewModelScope.launch {
            repository.delete(deviceId)
        }
    }
}