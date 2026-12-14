package com.deino.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.deino.core.designsystem.theme.DeinoPalette as P

/** Token khusus Deino di luar peran M3 (grup Figma deino/…). */
@Immutable
data class DeinoColors(
    /** Bayangan bawah tombol 3D primer. */
    val primaryShadow: Color,
    /** Bayangan bawah tombol 3D sekunder (emas). */
    val secondaryShadow: Color,
    /** Bayangan bawah tombol/kartu bergaris tepi. */
    val outlineShadow: Color,
    /** Warna chip streak. */
    val streak: Color,
    /** Warna poin/XP dan badge. */
    val xp: Color,
    /** Hijau tubuh maskot Deino. */
    val mascot: Color,
)

internal val DeinoLightColors = DeinoColors(
    primaryShadow = P.Green800,
    secondaryShadow = P.Gold700,
    outlineShadow = P.Neutral200,
    streak = P.Orange500,
    xp = P.Gold500,
    mascot = P.Green500,
)

internal val DeinoDarkColors = DeinoColors(
    primaryShadow = P.Green700,
    secondaryShadow = P.Gold900,
    outlineShadow = P.Neutral700,
    streak = P.Orange500,
    xp = P.Gold300,
    mascot = P.Green400,
)

internal val LocalDeinoColors = staticCompositionLocalOf { DeinoLightColors }
