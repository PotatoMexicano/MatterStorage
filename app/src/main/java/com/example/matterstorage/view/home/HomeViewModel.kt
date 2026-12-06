package com.example.matterstorage.view.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.matterstorage.data.repository.DeviceRepository
import com.example.matterstorage.domain.dto.DeviceItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.Normalizer
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: DeviceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUIState())
    val uiState: StateFlow<HomeUIState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeDevices().collect { list ->
                _uiState.update { it.copy(devices = list, isLoading = false) }
            }
        }

        viewModelScope.launch {
            repository.roomNames.collect { names ->
                _uiState.update { state ->
                    state.copy(
                        rooms = names,
                        selectedRoom = state.selectedRoom?.takeIf { it in names }
                    )
                }
            }
        }
    }

    fun onQueryChange(input: String) = _uiState.update { state -> state.copy(query = input) }
    fun onRoomSelected(room: String?) = _uiState.update { it.copy(selectedRoom = room) }
}

data class HomeUIState(
    val isLoading: Boolean = true,
    val query: String = "",
    val selectedRoom: String? = null,
    val rooms: List<String> = listOf(),
    val devices: List<DeviceItem> = listOf(),
) {
    val visibleDevices: List<DeviceItem>
        get() = devices.filter { device -> matchRoom(device) && matchesQuery(device) }

    val groupedDevices: Map<String?, List<DeviceItem>>
        get() = visibleDevices.groupBy { it.roomName }

    private fun matchRoom(device: DeviceItem): Boolean {
        return selectedRoom == null || device.roomName == selectedRoom
    }

    private fun matchesQuery(device: DeviceItem): Boolean {
        val text = query.trim().withoutAccents()
        if (text.isEmpty()) return true

        return listOfNotNull(device.name, device.brand, device.model)
            .any { it.withoutAccents().contains(text, ignoreCase = true) }
    }
}

private fun String.withoutAccents(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD).replace(
        Regex("\\p{Mn}+"), ""
    )