package com.example.ternakku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val TernakColorScheme = lightColorScheme(
    primary = GreenPrimary,
    onPrimary = Color.White,
    primaryContainer = GreenSoftBg,
    onPrimaryContainer = GreenPrimary,
    secondary = GreenHeroStart,
    onSecondary = Color.White,
    background = BgCream,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = BgCream,
    onSurfaceVariant = TextSecondary,
    outline = BorderLight,
    error = DangerRed,
    onError = Color.White,
    errorContainer = DangerSoftBg,
    onErrorContainer = DangerRed
)

@Composable
fun TernakKUTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TernakColorScheme,
        typography = Typography,
        content = content
    )
}
