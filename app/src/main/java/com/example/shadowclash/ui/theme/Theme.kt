package com.example.shadowclash.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = ShadowPurple,
    onPrimary = TextPrimary,
    primaryContainer = ShadowPurpleDark,
    onPrimaryContainer = ShadowPurpleLight,
    secondary = ShadowGold,
    onSecondary = ShadowBlack,
    secondaryContainer = ShadowGoldDark,
    onSecondaryContainer = ShadowGoldLight,
    tertiary = ShadowCrimson,
    onTertiary = TextPrimary,
    background = ShadowBlack,
    onBackground = TextPrimary,
    surface = ShadowDark,
    onSurface = TextPrimary,
    surfaceVariant = ShadowSurface,
    onSurfaceVariant = TextSecondary,
    outline = ShadowBorder
)

@Composable
fun ShadowClashTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
