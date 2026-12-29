package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = ForestTeal,
    onPrimary = Color.White,
    primaryContainer = ForestTealContainer,
    onPrimaryContainer = OnForestTealContainer,
    secondary = SunsetAmber,
    onSecondary = Color.White,
    secondaryContainer = SunsetAmberContainer,
    onSecondaryContainer = OnSunsetAmberContainer,
    tertiary = HighlandTerracotta,
    onTertiary = Color.White,
    tertiaryContainer = HighlandTerracottaContainer,
    onTertiaryContainer = OnHighlandTerracottaContainer,
    background = WarmIvory,
    onBackground = InkDark,
    surface = PurePaper,
    onSurface = InkDark,
    surfaceVariant = SandSurface,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = PurePaper,
    surfaceContainer = SandSurface,
    surfaceContainerHigh = SandSurfaceHigh,
    surfaceContainerHighest = Color(0xFFDFD4C1),
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant,
    error = ErrorCrimson,
    onError = Color.White,
    errorContainer = ErrorCrimsonContainer,
    onErrorContainer = Color(0xFF410002),
)

private val DarkColors = darkColorScheme(
    primary = NightTealPrimary,
    onPrimary = Color(0xFF00382C),
    primaryContainer = ForestTealLight,
    onPrimaryContainer = ForestTealContainer,
    secondary = NightAmberSecondary,
    onSecondary = Color(0xFF452700),
    secondaryContainer = Color(0xFF633A00),
    onSecondaryContainer = SunsetAmberContainer,
    tertiary = NightTerracottaTertiary,
    onTertiary = Color(0xFF561D09),
    tertiaryContainer = Color(0xFF743018),
    onTertiaryContainer = HighlandTerracottaContainer,
    background = NightForest,
    onBackground = WarmCreamText,
    surface = NightCard,
    onSurface = WarmCreamText,
    surfaceVariant = NightSurfaceHigh,
    onSurfaceVariant = WarmCreamMuted,
    surfaceContainerLowest = Color(0xFF091512),
    surfaceContainerLow = NightCard,
    surfaceContainer = NightSurfaceHigh,
    surfaceContainerHigh = NightSurfaceHighest,
    surfaceContainerHighest = Color(0xFF32544C),
    outline = NightOutline,
    outlineVariant = NightOutlineVariant,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun TsehayGibatTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
