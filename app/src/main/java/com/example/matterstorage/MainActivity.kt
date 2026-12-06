package com.example.matterstorage

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.matterstorage.data.repository.SettingsRepository
import com.example.matterstorage.navigation.NavigationWrapper
import com.example.matterstorage.ui.theme.MatterStorageTheme
import com.example.matterstorage.view.settings.ThemeOption
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var settings: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            val theme by settings.theme.collectAsStateWithLifecycle(
                initialValue = ThemeOption.SYSTEM
            )

            val darkTheme = when (theme) {
                ThemeOption.LIGHT -> false
                ThemeOption.DARK -> true
                ThemeOption.SYSTEM -> isSystemInDarkTheme()
            }

            DisposableEffect(darkTheme) {

                val transparent = android.graphics.Color.TRANSPARENT

                val style = if (darkTheme) {
                    SystemBarStyle.dark(transparent)
                } else {
                    SystemBarStyle.light(transparent, transparent)
                }

                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)

                onDispose { }
            }

            MatterStorageTheme(darkTheme = darkTheme) {
                NavigationWrapper()
            }
        }
    }
}