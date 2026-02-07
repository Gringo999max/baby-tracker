package com.babytracker.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = Pink400,
    onPrimary = SurfaceLight,
    primaryContainer = Pink100,
    onPrimaryContainer = Pink700,
    secondary = Purple500,
    onSecondary = SurfaceLight,
    secondaryContainer = Purple50,
    onSecondaryContainer = Purple400,
    tertiary = DiaperColor,
    onTertiary = SurfaceLight,
    background = BackgroundLight,
    onBackground = Neutral900,
    surface = SurfaceLight,
    onSurface = Neutral900,
    surfaceVariant = Neutral100,
    onSurfaceVariant = Neutral600,
    outline = Neutral300,
    error = Error,
    onError = SurfaceLight
)

private val DarkColorScheme = darkColorScheme(
    primary = Pink300,
    onPrimary = Pink700,
    primaryContainer = Pink600,
    onPrimaryContainer = Pink100,
    secondary = Purple200,
    onSecondary = Purple400,
    secondaryContainer = Purple400,
    onSecondaryContainer = Purple50,
    tertiary = DiaperColor,
    onTertiary = Neutral900,
    background = BackgroundDark,
    onBackground = Neutral100,
    surface = SurfaceDark,
    onSurface = Neutral100,
    surfaceVariant = CardDark,
    onSurfaceVariant = Neutral400,
    outline = Neutral700,
    error = Error,
    onError = Neutral900
)

@Composable
fun BabyTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = BabyTrackerTypography,
        content = content
    )
}
