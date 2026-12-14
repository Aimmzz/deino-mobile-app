package com.deino.core.designsystem.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * Ikon garis Deino dari Figma (frame "Ikon"), 24x24 dengan stroke 2.2.
 * Warna diatur lewat `tint` pada Icon().
 */
object DeinoIcons {
    val Quran: ImageVector by lazy {
        strokeIcon(
            "Quran",
            "M2 5C5 4 8 4 12 6V21C8 19 5 19 2 20V5Z",
            "M22 5C19 4 16 4 12 6V21C16 19 19 19 22 20V5Z",
        )
    }

    val Check: ImageVector by lazy { strokeIcon("Check", "M5 12.5L9.5 17L19 7.5") }

    val Cloud: ImageVector by lazy {
        strokeIcon(
            "Cloud",
            "M7 18C5.81 18.07 4.64 17.66 3.74 16.86C2.85 16.06 2.32 14.94 2.25 13.75C2.18 12.56 2.59 11.39 3.39 10.49" +
                "C4.19 9.6 5.31 9.07 6.5 9C6.92 7.77 7.72 6.72 8.79 5.99C9.87 5.26 11.14 4.89 12.44 4.95" +
                "C13.73 5.01 14.97 5.48 15.98 6.3C16.98 7.12 17.69 8.24 18 9.5C19.13 9.57 20.18 10.08 20.93 10.92" +
                "C21.68 11.77 22.07 12.87 22 14C21.93 15.13 21.42 16.18 20.58 16.93C19.73 17.68 18.63 18.07 17.5 18H7Z",
        )
    }

    val Clock: ImageVector by lazy {
        strokeIcon(
            "Clock",
            "M21 12C21 16.97 16.97 21 12 21C7.03 21 3 16.97 3 12C3 7.03 7.03 3 12 3C16.97 3 21 7.03 21 12Z",
            "M12 7V12L15 14",
        )
    }

    val Info: ImageVector by lazy {
        strokeIcon(
            "Info",
            "M21 12C21 16.97 16.97 21 12 21C7.03 21 3 16.97 3 12C3 7.03 7.03 3 12 3C16.97 3 21 7.03 21 12Z",
            "M12 11V16.5M12 7.8V8",
        )
    }

    private fun strokeIcon(name: String, vararg paths: String): ImageVector =
        ImageVector.Builder(
            name = "Deino.$name",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            paths.forEach { d ->
                addPath(
                    pathData = addPathNodes(d),
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = 2.2f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                )
            }
        }.build()
}
