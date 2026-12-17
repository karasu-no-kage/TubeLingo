package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = AzureBlue,
    onPrimary = SurfaceWhite,
    primaryContainer = AzureBlueLight,
    onPrimaryContainer = AzureBlueDark,
    secondary = EmeraldGreen,
    onSecondary = SurfaceWhite,
    secondaryContainer = EmeraldSurface,
    onSecondaryContainer = EmeraldDark,
    tertiary = AmberGold,
    onTertiary = SurfaceWhite,
    tertiaryContainer = AmberSurface,
    onTertiaryContainer = AmberDark,
    error = CoralRed,
    onError = SurfaceWhite,
    errorContainer = CoralSurface,
    onErrorContainer = CoralDark,
    background = SlateBackground,
    onBackground = InkPrimary,
    surface = SurfaceWhite,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceSubtle,
    onSurfaceVariant = InkSecondary,
    outline = CardBorder,
    outlineVariant = CardBorder
)

val TubeLingoShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun TubeLingoTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = TubeLingoTypography,
        shapes = TubeLingoShapes,
        content = content
    )
}
