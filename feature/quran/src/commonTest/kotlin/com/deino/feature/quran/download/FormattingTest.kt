package com.deino.feature.quran.download

import kotlin.test.Test
import kotlin.test.assertEquals

class FormattingTest {
    @Test
    fun formatsThousandsWithDots() {
        assertEquals("6.236", 6236.formatThousands())
        assertEquals("114", 114.formatThousands())
        assertEquals("1.000.000", 1_000_000.formatThousands())
    }

    @Test
    fun formatsMegabytesWithComma() {
        assertEquals("10,5 MB", 10_500_000L.formatMegabytes())
        assertEquals("0,0 MB", 0L.formatMegabytes())
        assertEquals("4,1 MB", 4_123_456L.formatMegabytes())
    }
}
