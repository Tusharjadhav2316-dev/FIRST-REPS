package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val FirstRepsLightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = WarmOffWhite,
    primaryContainer = ForestGreenContainer,
    onPrimaryContainer = ForestGreenDeep,
    secondary = LimeGreen,
    onSecondary = OnLimeGreen,
    secondaryContainer = LimeGreenSoft,
    onSecondaryContainer = ForestGreenDeep,
    tertiary = ForestGreenMuted,
    onTertiary = WarmOffWhite,
    tertiaryContainer = SurfaceTinted,
    onTertiaryContainer = InkPrimary,
    background = WarmOffWhite,
    onBackground = InkPrimary,
    surface = SurfaceCard,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceTinted,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = SurfaceCard,
    surfaceContainerLow = WarmOffWhite,
    surfaceContainer = SurfaceTinted,
    surfaceContainerHigh = SurfaceHigh,
    surfaceContainerHighest = SurfaceHigh,
    outline = OutlineStrong,
    outlineVariant = OutlineSubtle,
    error = ErrorRed,
    onError = SurfaceCard,
    errorContainer = ErrorRedBg,
    onErrorContainer = ErrorRed,
)

@Composable
fun FirstRepsTheme(
    content: @Composable () -> Unit,
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = true
            insetsController.isAppearanceLightNavigationBars = true
        }
    }

    MaterialTheme(
        colorScheme = FirstRepsLightColorScheme,
        typography = FirstRepsTypography,
        shapes = FirstRepsShapes,
        content = content,
    )
}
