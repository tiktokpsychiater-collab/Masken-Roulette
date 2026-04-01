package com.maskenapp2.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val MaskenDarkColors = darkColorScheme(
    primary = NeonPink,
    onPrimary = SmokeWhite,
    secondary = ToxicGreen,
    onSecondary = CoalBlack,
    tertiary = AcidLime,
    background = CoalBlack,
    onBackground = SmokeWhite,
    surface = Asphalt,
    onSurface = SmokeWhite,
    surfaceVariant = GunMetal,
    onSurfaceVariant = SmokeWhite,
    error = ErrorRed,
    onError = SmokeWhite
)

@Composable
fun MaskenApp2Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MaskenDarkColors,
        typography = MaskenTypography,
        content = content
    )
}