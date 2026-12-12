package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ArshadDarkColorScheme = darkColorScheme(
    primary = NeonPink,
    onPrimary = TextPrimary,
    primaryContainer = TwilightCard,
    onPrimaryContainer = RoseGlow,
    secondary = ElectricPurple,
    onSecondary = TextPrimary,
    secondaryContainer = ElevatedCard,
    onSecondaryContainer = SoftViolet,
    tertiary = VibrantMagenta,
    onTertiary = TextPrimary,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = CharcoalSurface,
    onSurface = TextPrimary,
    surfaceVariant = TwilightCard,
    onSurfaceVariant = TextSecondary,
    outline = SubtleBorder,
    outlineVariant = DeepBorderFallback,
    error = ErrorCoral,
    onError = ObsidianBg
)

private val DeepBorderFallback get() = SubtleBorder.copy(alpha = 0.5f)

val ArshadShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun ArshadAiTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ArshadDarkColorScheme,
        typography = AppTypography,
        shapes = ArshadShapes,
        content = content
    )
}
