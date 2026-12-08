package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme =
  lightColorScheme(
    primary = CobaltInk,
    onPrimary = OnCobaltInk,
    primaryContainer = CobaltMist,
    onPrimaryContainer = OnCobaltMist,
    secondary = SlateBlue,
    onSecondary = OnSlateBlue,
    secondaryContainer = GlacierTint,
    onSecondaryContainer = OnGlacierTint,
    tertiary = OchreAccent,
    onTertiary = OnOchreAccent,
    tertiaryContainer = HoneySurface,
    onTertiaryContainer = OnHoneySurface,
    background = AlabasterPaper,
    onBackground = InkCharcoal,
    surface = LinenCard,
    onSurface = InkCharcoal,
    surfaceVariant = ParchmentContainer,
    onSurfaceVariant = GraphiteMuted,
    surfaceContainerLowest = LinenCard,
    surfaceContainerLow = ParchmentLow,
    surfaceContainer = ParchmentContainer,
    surfaceContainerHigh = ParchmentHigh,
    outline = WarmRule,
    outlineVariant = SubtleRule,
    error = CrimsonError,
    onError = OnCrimsonError,
    errorContainer = CrimsonContainer,
    onErrorContainer = OnCrimsonContainer,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = SkyCobalt,
    onPrimary = OnSkyCobalt,
    primaryContainer = DeepCobaltContainer,
    onPrimaryContainer = OnDeepCobaltContainer,
    secondary = SoftSteel,
    onSecondary = OnSoftSteel,
    secondaryContainer = DeepSlateContainer,
    onSecondaryContainer = OnDeepSlateContainer,
    tertiary = WarmAmberGlow,
    onTertiary = OnWarmAmberGlow,
    tertiaryContainer = DeepAmberContainer,
    onTertiaryContainer = OnDeepAmberContainer,
    background = MidnightSlate,
    onBackground = WarmIvory,
    surface = MidnightCard,
    onSurface = WarmIvory,
    surfaceVariant = MidnightVariant,
    onSurfaceVariant = SilverGraphite,
    surfaceContainerLowest = MidnightSlate,
    surfaceContainerLow = MidnightCard,
    surfaceContainer = MidnightVariant,
    surfaceContainerHigh = DarkSubtleRule,
    outline = DarkRule,
    outlineVariant = DarkSubtleRule,
    error = SoftErrorDark,
    onError = OnSoftErrorDark,
    errorContainer = DeepErrorContainer,
    onErrorContainer = OnDeepErrorContainer,
  )

val ScanTextShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun ScanTextTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = ScanTextTypography,
    shapes = ScanTextShapes,
    content = content,
  )
}
