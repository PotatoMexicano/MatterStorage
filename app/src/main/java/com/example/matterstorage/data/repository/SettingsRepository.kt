package com.example.matterstorage.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.matterstorage.view.settings.ThemeOption
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton


private val Context.dataStore by preferencesDataStore(name = "settings")

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private object Keys {
        val THEME = stringPreferencesKey("theme")
        val BIOMETRIC = booleanPreferencesKey("biometric_enabled")
    }

    val theme: Flow<ThemeOption> = context.dataStore.data.map { prefs ->
        val saved = prefs[Keys.THEME]
        ThemeOption.entries.find { it.name == saved } ?: ThemeOption.SYSTEM
    }

    val biometricEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.BIOMETRIC] ?: true
    }

    suspend fun setTheme(option: ThemeOption) {
        context.dataStore.edit { it[Keys.THEME] = option.name }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BIOMETRIC] = enabled }
    }
}