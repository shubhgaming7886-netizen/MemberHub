package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = SleekBluePrimary,
    onPrimary = SleekBlueOnPrimary,
    primaryContainer = SleekDarkSurfaceVariant,
    onPrimaryContainer = SleekBlueContainer,
    secondary = SleekOrangeAccent,
    onSecondary = SleekBlueOnPrimary,
    secondaryContainer = SleekDarkSurfaceVariant,
    onSecondaryContainer = SleekDarkTextPrimary,
    background = SleekDarkBackground,
    surface = SleekDarkSurface,
    onBackground = SleekDarkTextPrimary,
    onSurface = SleekDarkTextPrimary,
    surfaceVariant = SleekDarkSurfaceVariant,
    onSurfaceVariant = SleekDarkTextSecondary,
    outline = SleekDarkBorder,
    outlineVariant = SleekDarkBorder
)

private val LightColorScheme = lightColorScheme(
    primary = SleekBluePrimary,
    onPrimary = SleekBlueOnPrimary,
    primaryContainer = SleekBlueContainer,
    onPrimaryContainer = SleekBlueOnContainer,
    secondary = SleekOrangeAccent,
    onSecondary = SleekBlueOnPrimary,
    secondaryContainer = SleekSurfaceVariant,
    onSecondaryContainer = SleekTextPrimary,
    background = SleekBackground,
    surface = SleekSurface,
    onBackground = SleekTextPrimary,
    onSurface = SleekTextPrimary,
    surfaceVariant = SleekSurfaceVariant,
    onSurfaceVariant = SleekOnSurfaceVariant,
    outline = SleekBorder,
    outlineVariant = SleekBorder
)

@Composable
fun MemberHubTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
