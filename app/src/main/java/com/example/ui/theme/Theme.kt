package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val EditorialDarkScheme =
  darkColorScheme(
    primary = PureWhite,
    onPrimary = Zinc950,
    primaryContainer = Zinc800,
    onPrimaryContainer = PureWhite,
    secondary = CinemaCrimson,
    onSecondary = PureWhite,
    secondaryContainer = CinemaCrimsonMuted,
    onSecondaryContainer = Zinc100,
    tertiary = StatusEmerald,
    onTertiary = Zinc950,
    background = Zinc950,
    onBackground = Zinc100,
    surface = Zinc900,
    onSurface = Zinc100,
    surfaceVariant = Zinc850,
    onSurfaceVariant = Zinc400,
    surfaceContainerLowest = Zinc950,
    surfaceContainerLow = Zinc900,
    surfaceContainer = Zinc850,
    surfaceContainerHigh = Zinc800,
    outline = Zinc700,
    outlineVariant = Zinc800,
    error = ErrorRed,
  )

private val EditorialLightScheme =
  lightColorScheme(
    primary = LightText,
    onPrimary = LightSurface,
    primaryContainer = LightSurfaceAlt,
    onPrimaryContainer = LightText,
    secondary = CinemaCrimson,
    onSecondary = LightSurface,
    background = LightBg,
    onBackground = LightText,
    surface = LightSurface,
    onSurface = LightText,
    surfaceVariant = LightSurfaceAlt,
    onSurfaceVariant = LightTextMuted,
    outline = LightBorder,
    outlineVariant = LightBorder,
  )

val MinimalShapes =
  Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(20.dp),
  )

@Composable
fun NekoStreamTheme(
  darkTheme: Boolean = true,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) EditorialDarkScheme else EditorialLightScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    shapes = MinimalShapes,
    content = content,
  )
}
