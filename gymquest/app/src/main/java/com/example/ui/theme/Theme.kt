package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SolariaDarkColorScheme = darkColorScheme(
    primary = SolariaGold,
    onPrimary = SolariaOnGold,
    primaryContainer = SolariaElevated,
    onPrimaryContainer = SolariaGoldLight,
    secondary = SolariaTerracotta,
    onSecondary = SolariaOnTerracotta,
    secondaryContainer = Color(0xFF422118),
    onSecondaryContainer = Color(0xFFFFDAD1),
    tertiary = SolariaCobalt,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF1A2D4A),
    onTertiaryContainer = Color(0xFFD6E6FF),
    background = SolariaObsidian,
    onBackground = SolariaParchment,
    surface = SolariaBasalt,
    onSurface = SolariaParchment,
    surfaceVariant = SolariaSlate,
    onSurfaceVariant = SolariaAsh,
    outline = SolariaBorder,
    outlineVariant = Color(0xFF2F2620),
    error = SolariaCrimson,
    onError = Color(0xFFFFFFFF),
)

private val GymQuestShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
)

@Composable
fun GymQuestTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = SolariaDarkColorScheme,
        typography = GymQuestTypography,
        shapes = GymQuestShapes,
        content = content,
    )
}
