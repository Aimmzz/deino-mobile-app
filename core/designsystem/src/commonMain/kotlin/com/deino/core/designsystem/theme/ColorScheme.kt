package com.deino.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import com.deino.core.designsystem.theme.DeinoPalette as P

/*
 * Pemetaan 1:1 dari koleksi Figma "Color Light" / "Color Dark" (grup m3/…).
 * Peran yang belum ada di Figma (background, surfaceContainerLowest/Low/Highest, surfaceDim/Bright)
 * diturunkan dari token terdekat dan ditandai "turunan".
 */

internal val DeinoLightColorScheme: ColorScheme = lightColorScheme(
    primary = P.Green600,
    onPrimary = P.Neutral0,
    primaryContainer = P.Green100,
    onPrimaryContainer = P.Green900,
    inversePrimary = P.Green300,
    secondary = P.Gold500,
    onSecondary = P.Neutral900,
    secondaryContainer = P.Gold100,
    onSecondaryContainer = P.Gold900,
    tertiary = P.Blue700,
    onTertiary = P.Neutral0,
    tertiaryContainer = P.Blue100,
    onTertiaryContainer = P.Blue900,
    error = P.Red700,
    onError = P.Neutral0,
    errorContainer = P.Red100,
    onErrorContainer = P.Red900,
    background = P.Neutral50, // turunan: = surface
    onBackground = P.Neutral900, // turunan: = onSurface
    surface = P.Neutral50,
    onSurface = P.Neutral900,
    surfaceVariant = P.Neutral100,
    onSurfaceVariant = P.Neutral600,
    surfaceTint = P.Green600,
    inverseSurface = P.Neutral800,
    inverseOnSurface = P.Neutral50,
    outline = P.Neutral400,
    outlineVariant = P.Neutral200,
    scrim = P.Neutral1000,
    surfaceBright = P.Neutral0, // turunan
    surfaceDim = P.Neutral100, // turunan
    surfaceContainerLowest = P.Neutral0, // turunan
    surfaceContainerLow = P.Neutral0, // turunan
    surfaceContainer = P.Neutral0,
    surfaceContainerHigh = P.Neutral100,
    surfaceContainerHighest = P.Neutral200, // turunan
)

internal val DeinoDarkColorScheme: ColorScheme = darkColorScheme(
    primary = P.Green400,
    onPrimary = P.Green950,
    primaryContainer = P.Green800,
    onPrimaryContainer = P.Green100,
    inversePrimary = P.Green600,
    secondary = P.Gold300,
    onSecondary = P.Gold900,
    secondaryContainer = P.Gold700,
    onSecondaryContainer = P.Gold100,
    tertiary = P.Blue500,
    onTertiary = P.Blue900,
    tertiaryContainer = P.Blue700,
    onTertiaryContainer = P.Blue100,
    error = P.Red500,
    onError = P.Neutral0,
    errorContainer = P.Red700,
    onErrorContainer = P.Red100,
    background = P.Neutral950, // turunan: = surface
    onBackground = P.Neutral50, // turunan: = onSurface
    surface = P.Neutral950,
    onSurface = P.Neutral50,
    surfaceVariant = P.Neutral800,
    onSurfaceVariant = P.Neutral300,
    surfaceTint = P.Green400,
    inverseSurface = P.Neutral100,
    inverseOnSurface = P.Neutral900,
    outline = P.Neutral500,
    outlineVariant = P.Neutral700,
    scrim = P.Neutral1000,
    surfaceBright = P.Neutral800, // turunan
    surfaceDim = P.Neutral950, // turunan
    surfaceContainerLowest = P.Neutral950, // turunan
    surfaceContainerLow = P.Neutral900, // turunan
    surfaceContainer = P.Neutral900,
    surfaceContainerHigh = P.Neutral800,
    surfaceContainerHighest = P.Neutral700, // turunan
)
