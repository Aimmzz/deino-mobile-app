package com.deino.core.designsystem.theme

import androidx.compose.ui.graphics.Color
import com.deino.core.designsystem.theme.DeinoPalette as P

/**
 * Warna label bookmark. Disimpan di database sebagai [key], jadi urutan dan nama enum boleh
 * berubah, tapi key jangan.
 */
enum class LabelColor(val key: String, val color: Color) {
    Green("green", P.Green600),
    Gold("gold", P.Gold500),
    Blue("blue", P.Blue700),
    Orange("orange", P.Orange500),
    Red("red", P.Red500),
    ;

    companion object {
        fun fromKey(key: String): LabelColor = entries.firstOrNull { it.key == key } ?: Green
    }
}
