package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.AppAccent

val LeanCoachShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LeanCoachTheme(
    darkTheme: Boolean = false,
    accent: AppAccent = AppAccent.LIME,
    content: @Composable () -> Unit
) {
    val accentColor = Color(accent.colorHex)
    val accentOnColor = Color(accent.onColorHex)
    val accentContainerLight = accentColor.copy(alpha = 0.20f)
    val accentContainerDark = accentColor.copy(alpha = 0.24f)

    // Ensure readable primary text/icons on light canvas for bright lime accent
    val lightPrimary = if (accent == AppAccent.LIME) Color(0xFF4D6B00) else accentColor
    val lightOnPrimary = if (accent == AppAccent.LIME) Color.White else accentOnColor

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = accentColor,
            onPrimary = accentOnColor,
            primaryContainer = accentContainerDark,
            onPrimaryContainer = OnSurfaceDark,
            secondary = SemanticColors.WorkoutOrange,
            onSecondary = Color.White,
            secondaryContainer = SemanticColors.WorkoutOrange.copy(alpha = 0.22f),
            onSecondaryContainer = Color(0xFFFFE4D6),
            tertiary = SemanticColors.HydrationCyan,
            onTertiary = Color(0xFF002A33),
            tertiaryContainer = SemanticColors.HydrationCyan.copy(alpha = 0.22f),
            onTertiaryContainer = Color(0xFFCFF6FC),
            background = CanvasDark,
            onBackground = OnSurfaceDark,
            surface = SurfaceDark,
            onSurface = OnSurfaceDark,
            surfaceVariant = SurfaceVariantDark,
            onSurfaceVariant = OnSurfaceVariantDark,
            outline = OutlineDark,
            outlineVariant = OutlineVariantDark
        )
    } else {
        lightColorScheme(
            primary = lightPrimary,
            onPrimary = lightOnPrimary,
            primaryContainer = accentContainerLight,
            onPrimaryContainer = OnSurfaceLight,
            secondary = SemanticColors.WorkoutOrange,
            onSecondary = Color.White,
            secondaryContainer = SemanticColors.WorkoutOrange.copy(alpha = 0.14f),
            onSecondaryContainer = Color(0xFF662400),
            tertiary = SemanticColors.HydrationCyan,
            onTertiary = Color.White,
            tertiaryContainer = SemanticColors.HydrationCyan.copy(alpha = 0.14f),
            onTertiaryContainer = Color(0xFF083E4A),
            background = CanvasLight,
            onBackground = OnSurfaceLight,
            surface = SurfaceLight,
            onSurface = OnSurfaceLight,
            surfaceVariant = SurfaceVariantLight,
            onSurfaceVariant = OnSurfaceVariantLight,
            outline = OutlineLight,
            outlineVariant = OutlineVariantLight
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = LeanCoachTypography,
        shapes = LeanCoachShapes,
        content = content
    )
}
