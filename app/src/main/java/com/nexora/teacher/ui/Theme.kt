package com.nexora.teacher.ui

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.nexora.teacher.ui.design.LocalNexoraPalette
import com.nexora.teacher.ui.design.LocalNexoraTypography
import com.nexora.teacher.ui.design.NexoraDarkPalette
import com.nexora.teacher.ui.design.NexoraLightPalette
import com.nexora.teacher.ui.design.NexoraPalette
import com.nexora.teacher.ui.design.nexoraTypography

private fun materialScheme(p: NexoraPalette, dark: Boolean) = if (dark) {
    darkColorScheme(
        primary = p.accent, onPrimary = p.onAccent, primaryContainer = p.accentSoft,
        onPrimaryContainer = p.accent,
        background = p.bg, onBackground = p.textPrimary,
        surface = p.surface, onSurface = p.textPrimary,
        surfaceVariant = p.surfaceElevated, onSurfaceVariant = p.textSecondary,
        surfaceContainer = p.bgSecondary, surfaceContainerHigh = p.surface,
        surfaceContainerHighest = p.surfaceElevated,
        outline = p.border, outlineVariant = p.border,
        error = p.error, onError = p.textPrimary, errorContainer = p.errorSoft,
        onErrorContainer = p.error
    )
} else {
    lightColorScheme(
        primary = p.accent, onPrimary = p.onAccent, primaryContainer = p.accentSoft,
        onPrimaryContainer = p.accent,
        background = p.bg, onBackground = p.textPrimary,
        surface = p.surface, onSurface = p.textPrimary,
        surfaceVariant = p.surfaceElevated, onSurfaceVariant = p.textSecondary,
        surfaceContainer = p.bgSecondary, surfaceContainerHigh = p.surface,
        surfaceContainerHighest = p.surfaceElevated,
        outline = p.border, outlineVariant = p.border,
        error = p.error, onError = p.textPrimary, errorContainer = p.errorSoft,
        onErrorContainer = p.error
    )
}

/**
 * Applies the Nexora palette, typography and Material 3 scheme.
 * The in-app language is applied by the Activity (see [withAppLocale]) so that
 * string resources, dialogs and activity-result launchers all share one context.
 */
@Composable
fun NexoraTheme(choice: String, content: @Composable () -> Unit) {
    val dark = choice == "Dark" || (choice == "System" && isSystemInDarkTheme())
    val palette = if (dark) NexoraDarkPalette else NexoraLightPalette
    val view = LocalView.current
    SideEffect {
        val window = (view.context as Activity).window
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }
    CompositionLocalProvider(
        LocalNexoraPalette provides palette,
        LocalNexoraTypography provides nexoraTypography()
    ) {
        MaterialTheme(colorScheme = materialScheme(palette, dark), content = content)
    }
}
