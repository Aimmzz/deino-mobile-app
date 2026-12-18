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

    val ArrowLeft: ImageVector by lazy { strokeIcon("ArrowLeft", "M19 12L5 12M5 12L11 6M5 12L11 18") }

    val ArrowRight: ImageVector by lazy { strokeIcon("ArrowRight", "M5 12L19 12M19 12L13 6M19 12L13 18") }

    val List: ImageVector by lazy {
        strokeIcon("List", "M9.5 6L20.5 6M9.5 12L20.5 12M9.5 18L20.5 18M5 6L5.1 6M5 12L5.1 12M5 18L5.1 18")
    }

    val Bookmark: ImageVector by lazy { strokeIcon("Bookmark", BOOKMARK) }

    val BookmarkFilled: ImageVector by lazy { filledIcon("BookmarkFilled", BOOKMARK) }

    val Play: ImageVector by lazy {
        filledIcon(
            "Play",
            "M8 5L8 18C8 18.8 8.9 19.3 9.6 18.8L19 12.3C19.6 11.9 19.6 11.1 19 10.7L9.6 4.2C8.9 3.7 8 4.2 8 5Z",
        )
    }

    val Pause: ImageVector by lazy {
        filledIcon(
            "Pause",
            "M7.5 5L9.5 5C10.05 5 10.5 5.45 10.5 6L10.5 18C10.5 18.55 10.05 19 9.5 19L7.5 19C6.95 19 6.5 18.55 6.5 18L6.5 6C6.5 5.45 6.95 5 7.5 5Z",
            "M14.5 5L16.5 5C17.05 5 17.5 5.45 17.5 6L17.5 18C17.5 18.55 17.05 19 16.5 19L14.5 19C13.95 19 13.5 18.55 13.5 18L13.5 6C13.5 5.45 13.95 5 14.5 5Z",
            outlined = false,
        )
    }

    val Copy: ImageVector by lazy {
        strokeIcon(
            "Copy",
            "M10.5 8L17.5 8C18.88 8 20 9.12 20 10.5L20 17.5C20 18.88 18.88 20 17.5 20L10.5 20C9.12 20 8 18.88 8 17.5L8 10.5C8 9.12 9.12 8 10.5 8Z",
            "M16 8L16 6C16 4.9 15.1 4 14 4L6 4C4.9 4 4 4.9 4 6L4 14C4 15.1 4.9 16 6 16L8 16",
        )
    }

    val Share: ImageVector by lazy {
        strokeIcon(
            "Share",
            "M21 5.5C21 6.88 19.88 8 18.5 8C17.12 8 16 6.88 16 5.5C16 4.12 17.12 3 18.5 3C19.88 3 21 4.12 21 5.5Z",
            "M9 12.5C9 13.88 7.88 15 6.5 15C5.12 15 4 13.88 4 12.5C4 11.12 5.12 10 6.5 10C7.88 10 9 11.12 9 12.5Z",
            "M21 18.5C21 19.88 19.88 21 18.5 21C17.12 21 16 19.88 16 18.5C16 17.12 17.12 16 18.5 16C19.88 16 21 17.12 21 18.5Z",
            "M8 11.1L15.6 7M8 13.5L15.6 17.6",
        )
    }

    val Close: ImageVector by lazy { strokeIcon("Close", "M6 6L18 18M18 6L6 18") }

    val Plus: ImageVector by lazy { strokeIcon("Plus", "M12 5L12 19", "M5 12L19 12") }

    val Search: ImageVector by lazy {
        strokeIcon(
            "Search",
            "M18 11.5C18 15.09 15.09 18 11.5 18C7.91 18 5 15.09 5 11.5C5 7.91 7.91 5 11.5 5C15.09 5 18 7.91 18 11.5Z",
            "M16 16L20 20",
        )
    }

    val Trash: ImageVector by lazy { strokeIcon("Trash", "M4 7L20 7", "M9 7L9 4L15 4L15 7", "M6 7L7 20L17 20L18 7") }

    val Home: ImageVector by lazy {
        strokeIcon("Home", "M3 10.5L12 3L21 10.5V20C21 20.55 20.55 21 20 21H15V15H9V21H4C3.45 21 3 20.55 3 20V10.5Z")
    }

    val Sholat: ImageVector by lazy {
        strokeIcon(
            "Sholat",
            "M4 21V12A8 8 0 0 1 20 12V21H4Z",
            "M12 2V4",
            "M9 21V17A3 3 0 0 1 15 17V21",
        )
    }

    val Target: ImageVector by lazy { strokeIcon("Target", "M5 21V4", "M5 4H17L14.5 8L17 12H5") }

    val Profile: ImageVector by lazy {
        strokeIcon("Profile", "M16 8A4 4 0 1 1 8 8A4 4 0 1 1 16 8Z", "M4 21C5 17 8 15 12 15C16 15 19 17 20 21")
    }

    val Flame: ImageVector by lazy {
        filledIcon(
            "Flame",
            "M12 2C13 6 18 8 18 14A6 6 0 0 1 6 14C6 11 8 9 9 8C9 10 10 11 11 11C11 7 10 5 12 2Z",
            outlined = false,
        )
    }

    val Pin: ImageVector by lazy {
        strokeIcon(
            "Pin",
            "M12 22C12 22 19 15 19 10A7 7 0 0 0 5 10C5 15 12 22 12 22Z",
            "M14.5 10A2.5 2.5 0 1 1 9.5 10A2.5 2.5 0 1 1 14.5 10Z",
        )
    }

    val ChevronDown: ImageVector by lazy { strokeIcon("ChevronDown", "M6 9L12 15L18 9") }

    val Bell: ImageVector by lazy { strokeIcon("Bell", BELL, "M10 21H14") }

    val BellOff: ImageVector by lazy { strokeIcon("BellOff", BELL, "M10 21H14", "M3 3L21 21") }

    val Speaker: ImageVector by lazy {
        strokeIcon(
            "Speaker",
            "M11 5L6 9H3V15H6L11 19V5Z",
            "M15.5 8.5C16.44 9.44 16.96 10.7 16.96 12C16.96 13.3 16.44 14.56 15.5 15.5",
            "M18.5 5.5C20.22 7.22 21.2 9.56 21.2 12C21.2 14.44 20.22 16.78 18.5 18.5",
        )
    }

    val Locate: ImageVector by lazy {
        strokeIcon(
            "Locate",
            "M19 12A7 7 0 1 1 5 12A7 7 0 1 1 19 12Z",
            "M14 12A2 2 0 1 1 10 12A2 2 0 1 1 14 12Z",
            "M12 2V5M12 19V22M2 12H5M19 12H22",
        )
    }

    val Moon: ImageVector by lazy { strokeIcon("Moon", "M20 14.5A8 8 0 1 1 9.5 4A6.5 6.5 0 0 0 20 14.5Z") }

    val Sun: ImageVector by lazy {
        strokeIcon(
            "Sun",
            "M16 12A4 4 0 1 1 8 12A4 4 0 1 1 16 12Z",
            "M12 2V4M12 20V22M4.9 4.9L6.3 6.3M17.7 17.7L19.1 19.1M2 12H4M20 12H22M4.9 19.1L6.3 17.7M17.7 6.3L19.1 4.9",
        )
    }

    val Leaf: ImageVector by lazy { strokeIcon("Leaf", "M5 19C5 11 10 5 20 4C19 14 13 19 5 19Z", "M5 19L13 11") }

    val Star: ImageVector by lazy {
        filledIcon("Star", "M12 2.5L14.9 8.6L21.5 9.4L16.6 13.9L17.9 20.5L12 17.2L6.1 20.5L7.4 13.9L2.5 9.4L9.1 8.6Z")
    }

    /** Bintang garis untuk favorit yang belum dipilih. */
    val StarOutline: ImageVector by lazy {
        strokeIcon("StarOutline", "M12 2.5L14.9 8.6L21.5 9.4L16.6 13.9L17.9 20.5L12 17.2L6.1 20.5L7.4 13.9L2.5 9.4L9.1 8.6Z")
    }

    /** Untaian tasbih. */
    val Tasbih: ImageVector by lazy {
        strokeIcon(
            "Tasbih",
            "M12 3A6.5 6.5 0 1 1 11.99 3",
            "M12 16V19M10.5 21H13.5",
            "M13 3A1 1 0 1 1 11 3A1 1 0 1 1 13 3Z",
        )
    }

    /** Dua tangan menengadah berdoa. */
    val Doa: ImageVector by lazy {
        strokeIcon(
            "Doa",
            "M11 20L11 12C11 10 9.5 8.5 8 7.5L5 5.5C4.2 5 3 5.5 3 6.5L3 13L7 18L7 20",
            "M13 20L13 12C13 10 14.5 8.5 16 7.5L19 5.5C19.8 5 21 5.5 21 6.5L21 13L17 18L17 20",
        )
    }

    /** Mangkuk, untuk menu makan. */
    val Bowl: ImageVector by lazy {
        strokeIcon("Bowl", "M3 11H21C21 16 17 20 12 20C7 20 3 16 3 11Z", "M8 7C8 5.5 9 5 9 4M12 7C12 5.5 13 5 13 4M16 7C16 5.5 17 5 17 4")
    }

    /** Topi toga, untuk edukasi. */
    val School: ImageVector by lazy {
        strokeIcon("School", "M2 9L12 4L22 9L12 14L2 9Z", "M6 11V16C6 16 8.5 18.5 12 18.5C15.5 18.5 18 16 18 16V11", "M22 9V14")
    }

    /** Kompas, untuk arah kiblat. */
    val Compass: ImageVector by lazy {
        strokeIcon(
            "Compass",
            "M21 12C21 16.97 16.97 21 12 21C7.03 21 3 16.97 3 12C3 7.03 7.03 3 12 3C16.97 3 21 7.03 21 12Z",
            "M15.5 8.5L13.5 13.5L8.5 15.5L10.5 10.5Z",
        )
    }

    private const val BELL = "M6 16V11A6 6 0 0 1 18 11V16L20 18H4L6 16Z"

    private const val BOOKMARK = "M6 4.5C6 3.7 6.7 3 7.5 3L16.5 3C17.3 3 18 3.7 18 4.5L18 21L12 17L6 21L6 4.5Z"

    private fun filledIcon(name: String, vararg paths: String, outlined: Boolean = true): ImageVector =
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
                    fill = SolidColor(Color.Black),
                    stroke = if (outlined) SolidColor(Color.Black) else null,
                    strokeLineWidth = 2.2f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                )
            }
        }.build()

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
