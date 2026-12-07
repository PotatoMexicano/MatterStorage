package com.example.matterstorage.view.addDeviceDetails

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.matterstorage.data.repository.DeviceRepository
import com.example.matterstorage.domain.dto.DeviceItem
import com.example.matterstorage.domain.dto.Ecosystem
import com.example.matterstorage.domain.matter.MatterQrParser
import com.example.matterstorage.domain.matter.QrError
import com.example.matterstorage.domain.matter.QrParseResult
import com.example.matterstorage.navigation.AddDeviceDetails
import com.example.matterstorage.navigation.EditDevice
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class AddDeviceDetailsViewModel @Inject constructor(
    savedStateHandler: SavedStateHandle, private val repository: DeviceRepository
) : ViewModel() {
    private val editingId: String? = savedStateHandler.get<String>(EditDevice::deviceId.name)

    private val deviceId: String = editingId ?: UUID.randomUUID().toString()

    private val scannedQr: String? = savedStateHandler.get<String>(AddDeviceDetails::qrPayload.name)

    private val _uiState = MutableStateFlow(AddDeviceDetailsUIState())
    val uiState: StateFlow<AddDeviceDetailsUIState> = _uiState.asStateFlow()

    init {
        val id = editingId

        if (id != null) {
            viewModelScope.launch {
                repository.getById(id)?.let { device ->
                    _uiState.value = AddDeviceDetailsUIState(
                        name = device.name,
                        room = device.roomName.orEmpty(),
                        brand = device.brand.orEmpty(),
                        model = device.model.orEmpty(),
                        qrCode = device.qrPayload,
                        manualCode = device.manualCode.orEmpty(),
                        iconKey = device.iconKey,
                        ecosystems = device.ecosystems
                    )
                }
            }
        } else if (!scannedQr.isNullOrBlank()) {
            _uiState.update { it.copy(qrCode = scannedQr.trim(), qrChecked = true) }
        }
    }

    val suggestions: StateFlow<FormSuggestions> = combine(
        repository.roomNames, repository.brandNames, repository.modelNames
    ) { rooms, brands, models ->
        FormSuggestions(rooms = rooms, brands = brands, models = models)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FormSuggestions())

    fun onModelChange(input: String) = _uiState.update { it.copy(model = input) }
    fun onNameChange(input: String) = _uiState.update { it.copy(name = input) }
    fun onRoomChange(input: String) = _uiState.update { it.copy(room = input) }
    fun onBrandChange(input: String) = _uiState.update { it.copy(brand = input) }
    fun onQRCodeChange(input: String) {
        val suffix = input.trim().uppercase().removePrefix("MT:")
        _uiState.update { it.copy(qrCode = "MT:$suffix") }
    }

    fun onManualCodeChange(input: String) = _uiState.update { it.copy(manualCode = input) }

    fun onSaveClick(onSaved: () -> Unit) {
        val state = _uiState.value

        val nameError = state.name.isBlank()
        val qrInvalid = MatterQrParser.parse(state.qrCode) is QrParseResult.Invalid

        _uiState.update { it.copy(nameError = nameError, qrChecked = true) }
        if (nameError || qrInvalid) return

        viewModelScope.launch {
            val existingName = repository.findDuplicateName(state.qrCode, deviceId)

            if (existingName != null) {
                _uiState.update { it.copy(duplicateName = existingName) }
            } else {
                saveDevice(onSaved)
            }
        }
    }

    fun onDuplicateConfirmed(onSaved: () -> Unit) {
        _uiState.update { it.copy(duplicateName = null) }
        viewModelScope.launch { saveDevice(onSaved) }
    }

    fun onDuplicateDimiss() {
        _uiState.update { it.copy(duplicateName = null) }
    }

    private suspend fun saveDevice(onSaved: () -> Unit) {
        val state = _uiState.value

        val device = DeviceItem(
            id = deviceId,
            name = state.name.trim(),
            roomName = state.room.trim().ifBlank { null },
            brand = state.brand.trim().ifBlank { null },
            model = state.model.trim().ifBlank { null },
            qrPayload = state.qrCode.trim(),
            manualCode = state.manualCode.trim().ifBlank { null },
            iconKey = state.iconKey,
            ecosystems = state.ecosystems
        )

        if (editingId == null) repository.add(device) else repository.update(device)
        onSaved()
    }

    fun onIconChange(key: String) = _uiState.update { it.copy(iconKey = key) }

    fun onEcosystemToggled(ecosystem: Ecosystem) = _uiState.update { state ->
        val updated = if (ecosystem in state.ecosystems) state.ecosystems - ecosystem
        else state.ecosystems + ecosystem
        state.copy(ecosystems = updated)
    }
}


data class AddDeviceDetailsUIState(
    val name: String = "",
    val room: String = "",
    val brand: String = "",
    val model: String = "",
    val qrCode: String = "MT:",
    val qrChecked: Boolean = false,
    val manualCode: String = "",
    val nameError: Boolean = false,
    val duplicateName: String? = null,
    val iconKey: String = "lightbulb",
    val ecosystems: List<Ecosystem> = emptyList(),
) {
    private val qrResult: QrParseResult
        get() = MatterQrParser.parse(qrCode)

    val qrError: QrError?
        get() = if (qrChecked) (qrResult as? QrParseResult.Invalid)?.error else null

    val qrValid: QrParseResult.Valid?
        get() = qrResult as? QrParseResult.Valid

    override fun toString(): String = "AddDeviceDetailsUIState(name=$name)"
}

data class FormSuggestions(
    val rooms: List<String> = emptyList(),
    val brands: List<String> = emptyList(),
    val models: List<String> = emptyList()
)