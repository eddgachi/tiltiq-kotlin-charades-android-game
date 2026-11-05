package com.example.tiltiq.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer,
    inversePrimary = InversePrimary,
    secondary = Secondary,
    onSecondary = OnSecondary,
    secondaryContainer = SecondaryContainer,
    onSecondaryContainer = OnSecondaryContainer,
    tertiary = Tertiary,
    onTertiary = OnTertiary,
    tertiaryContainer = TertiaryContainer,
    onTertiaryContainer = OnTertiaryContainer,
    background = Background,
    onBackground = OnBackground,
    surface = Surface,
    onSurface = OnSurface,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = OnSurfaceVariant,
    surfaceTint = SurfaceTint,
    surfaceDim = SurfaceDim,
    surfaceBright = SurfaceBright,
    surfaceContainerLowest = SurfaceContainerLowest,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    surfaceContainerHighest = SurfaceContainerHighest,
    outline = Outline,
    outlineVariant = OutlineVariant,
    inverseSurface = InverseSurface,
    inverseOnSurface = InverseOnSurface,
    error = ErrorColor,
    onError = OnErrorColor,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,
    primaryFixed = PrimaryFixed,
    onPrimaryFixed = OnPrimaryFixed,
    primaryFixedDim = PrimaryFixedDim,
    secondaryFixed = SecondaryFixed,
    onSecondaryFixed = OnSecondaryFixed,
    secondaryFixedDim = SecondaryFixedDim,
    tertiaryFixed = TertiaryFixed,
    onTertiaryFixed = OnTertiaryFixed,
    tertiaryFixedDim = TertiaryFixedDim
)

// The mockups only specify a light theme; this dark theme is derived using Material 3's
// "fixed/dim" roles (meant to stay constant across themes) so dark mode still reads as TiltIQ.
private val DarkColors = darkColorScheme(
    primary = PrimaryFixedDim,
    onPrimary = OnPrimaryFixed,
    primaryContainer = OnPrimaryFixedVariant,
    onPrimaryContainer = PrimaryFixed,
    inversePrimary = Primary,
    secondary = SecondaryFixedDim,
    onSecondary = OnSecondaryFixed,
    secondaryContainer = OnSecondaryFixedVariant,
    onSecondaryContainer = SecondaryFixed,
    tertiary = TertiaryFixedDim,
    onTertiary = OnTertiaryFixed,
    tertiaryContainer = OnTertiaryFixedVariant,
    onTertiaryContainer = TertiaryFixed,
    background = OnBackground,
    onBackground = SurfaceContainerHighest,
    surface = OnSurface,
    onSurface = SurfaceContainerHighest,
    surfaceVariant = OnSurfaceVariant,
    onSurfaceVariant = OutlineVariant,
    surfaceTint = PrimaryFixedDim,
    outline = Outline,
    outlineVariant = OnSurfaceVariant,
    inverseSurface = SurfaceContainerHighest,
    inverseOnSurface = OnBackground,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = OnErrorContainer,
    onErrorContainer = ErrorContainer
)

@Composable
fun TiltIQTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = TiltIQTypography,
        shapes = TiltIQShapes,
        content = content
    )
}
