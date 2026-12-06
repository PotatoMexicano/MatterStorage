package com.example.matterstorage.view.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.matterstorage.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settings: SettingsRepository
) : ViewModel() {

    val uiState: StateFlow<SettingsUIState> = combine(
        settings.theme,
        settings.biometricEnabled
    ) { theme, biometric ->
        SettingsUIState(theme = theme, biometricEnabled = biometric)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUIState()
    )

    fun onThemeChange(theme: ThemeOption) {
        viewModelScope.launch { settings.setTheme(theme) }
    }

    fun onBiometricChange(enabled: Boolean) {
        viewModelScope.launch { settings.setBiometricEnabled(enabled) }
    }
}

data class SettingsUIState(
    val theme: ThemeOption = ThemeOption.SYSTEM,
    val biometricEnabled: Boolean = false,
    val language: String = "Português (Brasil)"
)

enum class ThemeOption { LIGHT, DARK, SYSTEM }