package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val BoxShellColorScheme =
  darkColorScheme(
    primary = SoftPillLight,
    onPrimary = MatteCharcoal,
    secondary = SoftPillLight,
    onSecondary = DeepCharcoal,
    tertiary = RuleAccent,
    onTertiary = SoftPillLight,
    background = MatteCharcoal,
    onBackground = SoftPillLight,
    surface = MidGraphite,
    onSurface = SoftPillLight,
    surfaceVariant = SoftGraphite,
    onSurfaceVariant = MutedPillText,
    surfaceContainerLowest = DeepCharcoal,
    surfaceContainerLow = MatteCharcoal,
    surfaceContainer = MidGraphite,
    surfaceContainerHigh = ElevatedGraphite,
    outline = SoftBorder,
  )

@Composable
fun BoxShellTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = BoxShellColorScheme,
    typography = Typography,
    content = content,
  )
}
