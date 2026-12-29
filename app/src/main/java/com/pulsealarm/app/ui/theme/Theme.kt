package com.pulsealarm.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColors = darkColorScheme(
    primary          = AccentAmber,
    onPrimary        = AccentText,
    secondary        = AccentOrange,
    onSecondary      = AccentText,
    background       = BgDark,
    onBackground     = TextPrimary,
    surface          = SurfaceDark,
    onSurface        = TextPrimary,
    surfaceVariant   = Surface2Dark,
    onSurfaceVariant = TextMuted,
    outline          = BorderDark,
    error            = Danger,
)

@Composable
fun PulseAlarmTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkColors, typography = AppTypography, content = content)
}
