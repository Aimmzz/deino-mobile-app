package com.deino.core.quran.domain.reading

import kotlin.test.Test
import kotlin.test.assertEquals

class ArabicTextTest {
    @Test
    fun strayWaqfMarkIsJoinedAndSwappedForTheSupportedGlyph() {
        assertEquals("\u0646\u064E\u06D6", "\u0646\u064E \u08D6".attachStrayMarks())
    }

    @Test
    fun standaloneSymbolsKeepTheirSpace() {
        val rubElHizb = "\u06DE \u0627"
        assertEquals(rubElHizb, rubElHizb.attachStrayMarks())
    }
}
