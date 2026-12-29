package com.lamivpn.pro.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val LamiDarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = DeepNavy,
    secondary = VividPurple,
    onSecondary = TextPrimary,
    tertiary = CyberBlue,
    background = DeepNavy,
    onBackground = TextPrimary,
    surface = MidnightBlue,
    onSurface = TextPrimary,
    surfaceVariant = RoyalIndigo,
    onSurfaceVariant = TextSecondary,
    error = DangerRed
)

@Composable
fun LamiVpnProTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LamiDarkColorScheme,
        typography = LamiTypography,
        content = content
    )
}
