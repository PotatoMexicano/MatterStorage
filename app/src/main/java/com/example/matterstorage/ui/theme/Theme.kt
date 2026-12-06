package com.example.matterstorage.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = green_300,
    onPrimary = gray_900,
    primaryContainer = green_800,
    onPrimaryContainer = green_100,
    background = gray_900,
    onBackground = gray_100,
    surface = gray_850,
    onSurface = gray_100,
    onSurfaceVariant = gray_400,
    outline = gray_600,
    outlineVariant = gray_800,
    error = red_200
)

private val LightColorScheme = lightColorScheme(
    primary = green_700,
    onPrimary = white,
    primaryContainer = green_100,
    onPrimaryContainer = green_800,
    background = green_50,
    onBackground = gray_800,
    surface = white,
    onSurface = gray_800,
    onSurfaceVariant = gray_600,
    outline = gray_400,
    outlineVariant = gray_300,
    error = red_700
)

@Composable
fun MatterStorageTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}