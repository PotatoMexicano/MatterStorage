package com.example.matterstorage.domain.preferences

import com.example.matterstorage.view.settings.ThemeOption
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ThemePreferences @Inject constructor(){
    private val _theme = MutableStateFlow(ThemeOption.SYSTEM)

    val theme: StateFlow<ThemeOption> = _theme.asStateFlow()

    fun setTheme(option: ThemeOption){
        _theme.value = option
    }
}