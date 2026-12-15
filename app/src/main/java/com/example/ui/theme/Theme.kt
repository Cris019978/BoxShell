package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val BoxShellColorScheme =
  darkColorScheme(
    primary = IvoryInk,
    onPrimary = ObsidianBg,
    secondary = CyberCyan,
    onSecondary = VoidBlack,
    tertiary = AnomalyCrimson,
    onTertiary = IvoryInk,
    background = ObsidianBg,
    onBackground = IvoryInk,
    surface = SurfaceLow,
    onSurface = IvoryInk,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = MutedSlate,
    surfaceContainerLowest = VoidBlack,
    surfaceContainerLow = SurfaceLow,
    surfaceContainer = SurfaceCard,
    surfaceContainerHigh = SurfaceHigh,
    outline = OutlineSteel,
  )

@Composable
fun BoxShellTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = BoxShellColorScheme,
    typography = Typography,
    content = content,
  )
}
