package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SonoraDarkColorScheme = darkColorScheme(
    primary = SonoraCrimson,
    onPrimary = Color.White,
    primaryContainer = SonoraRose.copy(alpha = 0.22f),
    onPrimaryContainer = TextPrimary,
    secondary = SonoraCoral,
    onSecondary = Color.White,
    tertiary = ChromeCyan,
    background = ObsidianBlack,
    onBackground = TextPrimary,
    surface = DeepSpace,
    onSurface = TextPrimary,
    surfaceVariant = GlassTintDark,
    onSurfaceVariant = TextSecondary,
    outline = GlassHighlightSoft,
    outlineVariant = GlassHighlightStrong
)

@Composable
fun SonoraTheme(
    accentColor: Color = SonoraCrimson,
    content: @Composable () -> Unit
) {
    val dynamicAccentScheme = SonoraDarkColorScheme.copy(
        primary = accentColor,
        primaryContainer = accentColor.copy(alpha = 0.22f)
    )

    MaterialTheme(
        colorScheme = dynamicAccentScheme,
        typography = Typography,
        content = content
    )
}
