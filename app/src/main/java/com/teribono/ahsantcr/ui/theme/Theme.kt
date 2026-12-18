package com.teribono.ahsantcr.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = ForgeIndigo,
    onPrimary = Color.White,
    primaryContainer = SurfaceIndigoTint,
    onPrimaryContainer = ForgeIndigoDark,
    secondary = ForgeSky,
    onSecondary = Color.White,
    secondaryContainer = SurfaceSoftTint,
    onSecondaryContainer = InkCharcoal,
    tertiary = ForgeEmerald,
    onTertiary = Color.White,
    tertiaryContainer = SurfaceMintTint,
    onTertiaryContainer = InkCharcoal,
    background = CanvasOffWhite,
    onBackground = InkCharcoal,
    surface = SurfaceWhite,
    onSurface = InkCharcoal,
    surfaceVariant = SurfaceSoftTint,
    onSurfaceVariant = InkMuted,
    outline = BorderFocus,
    outlineVariant = BorderSubtle,
    error = ForgeRose,
    onError = Color.White,
    errorContainer = SurfaceRoseTint,
    onErrorContainer = ForgeRose
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF818CF8),
    onPrimary = Color(0xFF1E1B4B),
    primaryContainer = Color(0xFF312E81),
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = Color(0xFF38BDF8),
    onSecondary = Color(0xFF082F49),
    background = DarkCanvas,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkMuted,
    outline = Color(0xFF4F46E5),
    outlineVariant = DarkBorder,
    error = Color(0xFFFB7185),
    onError = Color(0xFF4C0519)
)

val TeriBonoShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun TeriBonoTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = TeriBonoTypography,
        shapes = TeriBonoShapes,
        content = content
    )
}
