package com.nexora.teacher.ui

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val Dark = darkColorScheme(
    primary = Color(0xFF19D3F3), onPrimary = Color(0xFF050608),
    background = Color(0xFF050608), onBackground = Color.White,
    surface = Color(0xFF050608), onSurface = Color.White, onSurfaceVariant = Color(0xFF9CA3AF),
    surfaceContainer = Color(0xFF101318), surfaceContainerHigh = Color(0xFF181D24),
    surfaceContainerHighest = Color(0xFF181D24)
)
private val Light = lightColorScheme(primary = Color(0xFF00677A))

@Composable
fun NexoraTheme(choice: String, content: @Composable () -> Unit) {
    val dark = choice == "Dark" || (choice == "System" && isSystemInDarkTheme())
    val view = LocalView.current
    SideEffect {
        val window = (view.context as Activity).window
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }
    MaterialTheme(colorScheme = if (dark) Dark else Light, content = content)
}
