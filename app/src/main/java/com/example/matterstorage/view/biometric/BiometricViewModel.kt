package com.example.matterstorage.view.biometric

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.matterstorage.data.repository.SettingsRepository
import com.example.matterstorage.security.BiometricAvailibility
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class LockStatus {
    CHECKING,
    LOCKED,
    OPEN,
    NO_BIOMETRIC
}

@HiltViewModel
class BiometricViewModel @Inject constructor(
    private val settings: SettingsRepository,
    private val availability: BiometricAvailibility
) : ViewModel() {

    private val _status = MutableStateFlow(LockStatus.CHECKING)

    val status: StateFlow<LockStatus> = _status.asStateFlow()

    init {
        viewModelScope.launch {
            val enabled = settings.biometricEnabled.first()

            _status.value = when {
                !enabled -> LockStatus.OPEN
                !availability.isAvailable() -> LockStatus.NO_BIOMETRIC
                else -> LockStatus.LOCKED
            }
        }
    }
}

data class BiometricUIState(
    val isBiometricRegistered: Boolean = false
)