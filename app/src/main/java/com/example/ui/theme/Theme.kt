package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val SrmDarkColorScheme = darkColorScheme(
    primary = SrmPrimary,
    onPrimary = SrmOnBackground,
    primaryContainer = SrmAccent,
    onPrimaryContainer = SrmOnBackground,
    secondary = SrmSurfaceVariant,
    onSecondary = SrmOnBackground,
    secondaryContainer = SrmSurfaceVariant,
    onSecondaryContainer = SrmOnBackground,
    tertiary = SrmPrimaryGlow,
    onTertiary = SrmOnBackground,
    background = SrmBackground,
    onBackground = SrmOnBackground,
    surface = SrmSurface,
    onSurface = SrmOnBackground,
    surfaceVariant = SrmSurfaceVariant,
    onSurfaceVariant = SrmMutedText,
    outline = SrmBorder,
    outlineVariant = SrmInputBorder,
    error = SrmDestructive,
    onError = SrmOnBackground
)

@Composable
fun SrmEsportsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SrmDarkColorScheme,
        typography = SrmTypography,
        content = content
    )
}
