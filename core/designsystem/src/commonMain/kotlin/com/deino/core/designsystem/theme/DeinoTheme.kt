package com.deino.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

/**
 * Tema Deino: Material 3 dengan ColorScheme, Typography, dan Shapes dari Figma,
 * plus token tambahan lewat [DeinoTheme.colors] dan [DeinoTheme.textStyles].
 */
@Composable
fun DeinoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DeinoDarkColorScheme else DeinoLightColorScheme
    val deinoColors = if (darkTheme) DeinoDarkColors else DeinoLightColors

    CompositionLocalProvider(
        LocalDeinoColors provides deinoColors,
        LocalDeinoTextStyles provides deinoTextStyles(),
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = deinoTypography(),
            shapes = DeinoShapes,
            content = content,
        )
    }
}

object DeinoTheme {
    val colors: DeinoColors
        @Composable @ReadOnlyComposable
        get() = LocalDeinoColors.current

    val textStyles: DeinoTextStyles
        @Composable @ReadOnlyComposable
        get() = LocalDeinoTextStyles.current

    val spacing: DeinoSpacing get() = DeinoSpacing
    val radius: DeinoRadius get() = DeinoRadius
}
