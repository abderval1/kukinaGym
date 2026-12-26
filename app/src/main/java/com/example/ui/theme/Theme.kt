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
    accent: AppAccent = AppAccent.ORANGE,
    content: @Composable () -> Unit
) {
    val accentColor = Color(accent.colorHex)
    val accentOnColor = Color(accent.onColorHex)
    val accentContainerLight = accentColor.copy(alpha = 0.16f)
    val accentContainerDark = accentColor.copy(alpha = 0.22f)

    // Ensure readable primary text/icons on light canvas for bright accents
    val lightPrimary = when (accent) {
        AppAccent.LIME -> Color(0xFF4D6B00)
        AppAccent.ORANGE -> Color(0xFFEA580C)
        else -> accentColor
    }
    val lightOnPrimary = if (accent == AppAccent.LIME) Color.White else accentOnColor

    // Pair Orange primary with Cobalt secondary so complementary actions stand out cleanly
    val secondaryColor = if (accent == AppAccent.ORANGE) {
        SemanticColors.CobaltSecondary
    } else {
        SemanticColors.WorkoutOrange
    }
    val secondaryDarkContainerText = if (accent == AppAccent.ORANGE) {
        Color(0xFFDBEAFE)
    } else {
        Color(0xFFFFE4D6)
    }
    val secondaryLightContainerText = if (accent == AppAccent.ORANGE) {
        Color(0xFF1E3A8A)
    } else {
        Color(0xFF662400)
    }

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = accentColor,
            onPrimary = accentOnColor,
            primaryContainer = accentContainerDark,
            onPrimaryContainer = OnSurfaceDark,
            secondary = secondaryColor,
            onSecondary = Color.White,
            secondaryContainer = secondaryColor.copy(alpha = 0.22f),
            onSecondaryContainer = secondaryDarkContainerText,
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
            secondary = secondaryColor,
            onSecondary = Color.White,
            secondaryContainer = secondaryColor.copy(alpha = 0.14f),
            onSecondaryContainer = secondaryLightContainerText,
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
