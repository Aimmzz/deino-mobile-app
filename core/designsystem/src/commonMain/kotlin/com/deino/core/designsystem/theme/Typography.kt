package com.deino.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.sp
import com.deino.core.designsystem.resources.Res
import com.deino.core.designsystem.resources.amiri_bold
import com.deino.core.designsystem.resources.amiri_regular
import com.deino.core.designsystem.resources.nunito_bold
import com.deino.core.designsystem.resources.nunito_extrabold
import com.deino.core.designsystem.resources.nunito_medium
import com.deino.core.designsystem.resources.nunito_regular
import com.deino.core.designsystem.resources.nunito_semibold
import org.jetbrains.compose.resources.Font

@Composable
internal fun nunitoFontFamily() = FontFamily(
    Font(Res.font.nunito_regular, FontWeight.Normal),
    Font(Res.font.nunito_medium, FontWeight.Medium),
    Font(Res.font.nunito_semibold, FontWeight.SemiBold),
    Font(Res.font.nunito_bold, FontWeight.Bold),
    Font(Res.font.nunito_extrabold, FontWeight.ExtraBold),
)

@Composable
internal fun amiriFontFamily() = FontFamily(
    Font(Res.font.amiri_regular, FontWeight.Normal),
    Font(Res.font.amiri_bold, FontWeight.Bold),
)

private fun nunito(family: FontFamily, weight: FontWeight, size: Int, lineHeight: Int) = TextStyle(
    fontFamily = family,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = 0.sp,
)

/**
 * Text style Figma "M3/…" (Nunito). Gaya yang belum ada di Figma (displayMedium/Small,
 * headlineMedium, titleSmall, bodySmall, labelMedium) diturunkan dengan skala M3.
 */
@Composable
internal fun deinoTypography(): Typography {
    val n = nunitoFontFamily()
    return Typography(
        displayLarge = nunito(n, FontWeight.ExtraBold, 48, 56),
        displayMedium = nunito(n, FontWeight.ExtraBold, 40, 48), // turunan
        displaySmall = nunito(n, FontWeight.ExtraBold, 36, 44), // turunan
        headlineLarge = nunito(n, FontWeight.ExtraBold, 32, 40),
        headlineMedium = nunito(n, FontWeight.ExtraBold, 28, 36), // turunan
        headlineSmall = nunito(n, FontWeight.Bold, 24, 32),
        titleLarge = nunito(n, FontWeight.Bold, 22, 28),
        titleMedium = nunito(n, FontWeight.Bold, 16, 24),
        titleSmall = nunito(n, FontWeight.Bold, 14, 20), // turunan
        bodyLarge = nunito(n, FontWeight.Medium, 16, 24),
        bodyMedium = nunito(n, FontWeight.Medium, 14, 20),
        bodySmall = nunito(n, FontWeight.Medium, 12, 16), // turunan
        labelLarge = nunito(n, FontWeight.ExtraBold, 15, 20),
        labelMedium = nunito(n, FontWeight.Bold, 13, 16), // turunan
        labelSmall = nunito(n, FontWeight.Bold, 12, 16),
    )
}

/** Gaya teks khusus Deino di luar skala M3. */
@Immutable
data class DeinoTextStyles(
    /** Figma "Deino/Ayat": teks Arab Al-Qur'an (Amiri 28/52). */
    val ayat: TextStyle,
)

@Composable
internal fun deinoTextStyles(): DeinoTextStyles = DeinoTextStyles(
    ayat = TextStyle(
        fontFamily = amiriFontFamily(),
        fontWeight = FontWeight.Normal,
        fontSize = 28.sp,
        lineHeight = 52.sp,
        textDirection = TextDirection.Rtl,
    ),
)

internal val LocalDeinoTextStyles = staticCompositionLocalOf { DeinoTextStyles(ayat = TextStyle.Default) }
