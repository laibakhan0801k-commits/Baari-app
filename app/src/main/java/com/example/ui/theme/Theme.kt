package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CleanLightColorScheme = lightColorScheme(
    primary = MohallaTealPrimary,
    onPrimary = MohallaTealOn,
    primaryContainer = MohallaTealLight,
    onPrimaryContainer = MohallaTealDark,
    secondary = MohallaBlue,
    onSecondary = Color.White,
    secondaryContainer = MohallaBlueContainer,
    onSecondaryContainer = MohallaBlue,
    tertiary = MohallaPurple,
    tertiaryContainer = MohallaPurpleContainer,
    background = MohallaBgLight,
    surface = MohallaCardSurface,
    surfaceVariant = Color(0xFFF1F5F9),
    onBackground = MohallaTextDark,
    onSurface = MohallaTextDark,
    onSurfaceVariant = MohallaTextMuted,
    outline = MohallaBorderLight,
    error = MohallaAlertRed,
    errorContainer = MohallaAlertRedContainer
)

@Composable
fun MohallaMonitorTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    // Strictly force clean light color scheme for Mohalla Mind
    MaterialTheme(
        colorScheme = CleanLightColorScheme,
        typography = Typography,
        content = content
    )
}

