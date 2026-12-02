package com.ifpe.recycly.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView

private val LightColorScheme = lightColorScheme(
    primary = RecyclyGreen,
    onPrimary = Color.White,
    primaryContainer = RecyclySoftGreen,
    onPrimaryContainer = RecyclyDark,
    secondary = RecyclyGreenLight,
    onSecondary = Color.White,
    secondaryContainer = RecyclyLightGray,
    onSecondaryContainer = RecyclyDark,
    tertiary = RecyclyEarth,
    background = RecyclyCream,
    onBackground = RecyclyDark,
    surface = Color.White,
    onSurface = RecyclyDark,
    surfaceVariant = RecyclyLightGray,
    onSurfaceVariant = RecyclyGray
)

private val DarkColorScheme = darkColorScheme(
    primary = RecyclyMint,
    onPrimary = RecyclyDark,
    primaryContainer = RecyclyGreen,
    onPrimaryContainer = Color.White,
    secondary = RecyclyGreenLight,
    background = Color(0xFF121B16),
    onBackground = Color.White,
    surface = Color(0xFF1A2620),
    onSurface = Color.White
)

@Composable
fun RecyclyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
