package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val StudioDarkColorScheme = darkColorScheme(
    primary = AmberGold,
    onPrimary = Color(0xFF1E1200),
    primaryContainer = AmberContainer,
    onPrimaryContainer = AmberGlow,
    secondary = ElectricTeal,
    onSecondary = TealDeep,
    secondaryContainer = TealContainer,
    onSecondaryContainer = TealBright,
    tertiary = CoralRose,
    onTertiary = Color(0xFF2B0000),
    tertiaryContainer = CoralContainer,
    onTertiaryContainer = Color(0xFFFFB4AB),
    background = StudioObsidian,
    onBackground = StudioIvory,
    surface = StudioObsidian,
    onSurface = StudioIvory,
    surfaceVariant = StudioSurfaceElevated,
    onSurfaceVariant = StudioSlateMuted,
    surfaceContainerLowest = Color(0xFF090C0F),
    surfaceContainerLow = StudioCharcoal,
    surfaceContainer = StudioSurface,
    surfaceContainerHigh = StudioSurfaceElevated,
    surfaceContainerHighest = StudioSurfaceHighest,
    outline = StudioOutline,
    outlineVariant = StudioOutlineVariant,
    error = CoralRose,
    onError = Color(0xFF310002),
    errorContainer = CoralContainer,
    onErrorContainer = Color(0xFFFFDAD6),
)

private val StudioLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = Color.White,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = Color(0xFFC24136),
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightBackground,
    onSurface = LightOnBackground,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = LightSurface,
    surfaceContainer = LightSurfaceVariant,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = Color(0xFFDBD4C7),
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
)

private val StudioShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun SwarCloneTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) StudioDarkColorScheme else StudioLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = StudioShapes,
        content = content,
    )
}
