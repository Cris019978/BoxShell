package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BoxShellPureDarkScheme =
  darkColorScheme(
    primary = CrispWhite,
    onPrimary = PureBlack,
    primaryContainer = ElevatedCarbon,
    onPrimaryContainer = CrispWhite,
    secondary = SoftWhite,
    onSecondary = PureBlack,
    secondaryContainer = CarbonSurface,
    onSecondaryContainer = SoftWhite,
    tertiary = RuleBreakCrimson,
    onTertiary = CrispWhite,
    background = PureBlack,
    onBackground = CrispWhite,
    surface = CarbonSurface,
    onSurface = CrispWhite,
    surfaceVariant = ElevatedCarbon,
    onSurfaceVariant = MutedSteel,
    surfaceContainerLowest = PureBlack,
    surfaceContainerLow = CarbonSurface,
    surfaceContainer = ElevatedCarbon,
    surfaceContainerHigh = CompletedTint,
    outline = SubtleBorder,
    outlineVariant = StrongBorder,
  )

val BoxShellShapes =
  Shapes(
    small = RoundedCornerShape(50),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(50),
  )

@Composable
fun BoxShellTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = BoxShellPureDarkScheme,
    typography = Typography,
    shapes = BoxShellShapes,
    content = content,
  )
}
