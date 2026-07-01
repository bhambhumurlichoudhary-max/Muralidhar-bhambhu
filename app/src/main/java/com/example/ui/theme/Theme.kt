package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = iOSAmber,
    secondary = iOSBlue,
    tertiary = iOSGreen,
    background = iOSBlack,
    surface = iOSSurface,
    onBackground = iOSWhite,
    onSurface = iOSWhite,
    surfaceVariant = iOSSurfaceVariant,
    onSurfaceVariant = iOSGray
)

private val LightColorScheme = lightColorScheme(
    primary = iOSAmber,
    secondary = iOSBlue,
    tertiary = iOSGreen,
    background = iOSLightBg,
    surface = iOSLightSurface,
    onBackground = iOSBlack,
    onSurface = iOSBlack,
    surfaceVariant = iOSLightSurfaceVariant,
    onSurfaceVariant = iOSGray
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // We can allow users to toggle or default to dark mode, which is standard for photo editors
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
