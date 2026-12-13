package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val MetallicDarkColorScheme = darkColorScheme(
    primary = ChromeSilver,
    onPrimary = ObsidianBlack,
    primaryContainer = BrushedSteelElevated,
    onPrimaryContainer = PlatinumHighlight,
    secondary = BrushedAluminum,
    onSecondary = ObsidianBlack,
    secondaryContainer = GunmetalSurface,
    onSecondaryContainer = ChromeSilver,
    tertiary = MetallicConnectedGlow,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = PlatinumHighlight,
    surface = DeepNavyBlack,
    onSurface = PlatinumHighlight,
    surfaceVariant = SteelCardSurface,
    onSurfaceVariant = BrushedAluminum,
    outline = SilverEdgeBorder,
    outlineVariant = SubtleSteelBorder
)

@Composable
fun DaniVpnTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MetallicDarkColorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    DaniVpnTheme(content = content)
}
