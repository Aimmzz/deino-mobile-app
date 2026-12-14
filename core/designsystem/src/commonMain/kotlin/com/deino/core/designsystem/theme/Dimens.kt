package com.deino.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Koleksi Figma "Dimensi": spacing/…. */
@Immutable
object DeinoSpacing {
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val lg: Dp = 16.dp
    val xl: Dp = 24.dp
    val xxl: Dp = 32.dp
    val xxxl: Dp = 48.dp
}

/** Koleksi Figma "Dimensi": radius/… dan button/depth. */
@Immutable
object DeinoRadius {
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val lg: Dp = 16.dp
    val xl: Dp = 24.dp
    val full: Dp = 999.dp

    /** Tinggi "bayangan" tombol 3D, hilang saat ditekan. */
    val buttonDepth: Dp = 4.dp
}

internal val DeinoShapes = Shapes(
    extraSmall = RoundedCornerShape(DeinoRadius.sm),
    small = RoundedCornerShape(DeinoRadius.sm),
    medium = RoundedCornerShape(DeinoRadius.md),
    large = RoundedCornerShape(DeinoRadius.lg),
    extraLarge = RoundedCornerShape(DeinoRadius.xl),
)
